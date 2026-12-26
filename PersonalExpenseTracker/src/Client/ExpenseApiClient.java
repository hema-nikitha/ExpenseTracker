package Client;

import Model.Expense;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

// Talks to the Spring Boot Expense Tracker API with Java's built-in HttpClient.
// The console app no longer touches expenses.txt; every read and write goes through here.
public class ExpenseApiClient {

    private final String baseUrl;
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();   // one HttpClient is safe to share between threads

    private volatile String token;   // the JWT "ticket" we get at login
    private String username;
    private String password;         // kept in memory only, to log in again when the token expires
    private String role;

    public ExpenseApiClient(String baseUrl) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }

    // API address: the EXPENSE_API_URL environment variable, or the normal local address
    public static String defaultUrl() {
        String url = System.getenv("EXPENSE_API_URL");
        return (url == null || url.isBlank()) ? "http://localhost:8080" : url.trim();
    }

    public String getBaseUrl() { return baseUrl; }
    public String getUsername() { return username; }
    public String getRole() { return role; }

    // ---------- login ----------

    public synchronized void login(String user, String pass) {
        saveToken(send("POST", "/api/auth/login", credentialsJson(user, pass), false), user, pass);
    }

    public synchronized void register(String user, String pass) {
        saveToken(send("POST", "/api/auth/register", credentialsJson(user, pass), false), user, pass);
    }

    private void saveToken(Object answer, String user, String pass) {
        Map<?, ?> body = (Map<?, ?>) answer;
        this.token = (String) body.get("token");
        this.role = (String) body.get("role");
        this.username = user;
        this.password = pass;
    }

    private static String credentialsJson(String user, String pass) {
        return "{\"username\":" + Json.quote(user) + ",\"password\":" + Json.quote(pass) + "}";
    }

    // ---------- expenses ----------

    public List<Expense> getAllExpenses() {
        List<Expense> expenses = new ArrayList<>();
        for (Object item : (List<?>) send("GET", "/api/expenses", null, true)) {
            expenses.add(toExpense(item));
        }
        return expenses;
    }

    // Returns null when the ID does not exist (404)
    public Expense getExpense(int id) {
        try {
            return toExpense(send("GET", "/api/expenses/" + id, null, true));
        } catch (ApiException e) {
            if (e.getStatus() == 404) return null;
            throw e;
        }
    }

    public Expense addExpense(Expense expense) {
        return toExpense(send("POST", "/api/expenses", toJson(expense), true));
    }

    public Expense updateExpense(int id, Expense expense) {
        return toExpense(send("PUT", "/api/expenses/" + id, toJson(expense), true));
    }

    public void deleteExpense(int id) {
        send("DELETE", "/api/expenses/" + id, null, true);
    }

    public double getTotal() {
        return number(((Map<?, ?>) send("GET", "/api/expenses/total", null, true)).get("total"));
    }

    public double getMonthlyTotal(int year, int month) {
        Object answer = send("GET", "/api/expenses/reports/monthly?year=" + year + "&month=" + month, null, true);
        return number(((Map<?, ?>) answer).get("total"));
    }

    public Map<String, Double> getCategoryTotals() {
        Map<?, ?> report = (Map<?, ?>) send("GET", "/api/expenses/reports/category", null, true);
        Map<String, Double> totals = new TreeMap<>();
        for (Map.Entry<?, ?> e : ((Map<?, ?>) report.get("totals")).entrySet()) {
            totals.put((String) e.getKey(), number(e.getValue()));
        }
        return totals;
    }

    public String backup() {
        return message(send("POST", "/api/expenses/backup", null, true));
    }

    public String restore() {
        return message(send("POST", "/api/expenses/restore", null, true));
    }

    // Replace ALL expenses with this list (ADMIN only). Used for the .ser restore.
    public String importAll(List<Expense> expenses) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < expenses.size(); i++) {
            if (i > 0) sb.append(',');
            sb.append(toJson(expenses.get(i)));
        }
        return message(send("POST", "/api/expenses/import", sb.append(']').toString(), true));
    }

    // ---------- the one method that really sends HTTP requests ----------

    private Object send(String method, String path, String jsonBody, boolean needsToken) {
        HttpResponse<String> response = call(method, path, jsonBody, needsToken);

        // Token expired? Log in again once with the saved username and password, then retry.
        if (response.statusCode() == 401 && needsToken && username != null) {
            synchronized (this) {
                login(username, password);
            }
            response = call(method, path, jsonBody, true);
        }

        String body = response.body();
        if (response.statusCode() >= 400) {
            throw new ApiException(response.statusCode(), errorMessage(response.statusCode(), body));
        }
        return (body == null || body.isBlank()) ? null : Json.parse(body);
    }

    private HttpResponse<String> call(String method, String path, String jsonBody, boolean needsToken) {
        HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        if (needsToken && token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        if (jsonBody != null) {
            request.header("Content-Type", "application/json")
                    .method(method, HttpRequest.BodyPublishers.ofString(jsonBody));
        } else {
            request.method(method, HttpRequest.BodyPublishers.noBody());
        }
        try {
            return http.send(request.build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new ApiException(0, "Cannot reach the Expense API at " + baseUrl
                    + ". Is the Spring Boot app running?");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new ApiException(0, "Request was interrupted");
        }
    }

    // Turns the API's ErrorResponse JSON into one readable line
    private static String errorMessage(int status, String body) {
        try {
            Map<?, ?> error = (Map<?, ?>) Json.parse(body);
            StringBuilder sb = new StringBuilder(String.valueOf(error.get("message")));
            Object fields = error.get("fieldErrors");
            if (fields instanceof Map && !((Map<?, ?>) fields).isEmpty()) {
                sb.append(" (");
                boolean first = true;
                for (Map.Entry<?, ?> f : ((Map<?, ?>) fields).entrySet()) {
                    if (!first) sb.append("; ");
                    sb.append(f.getKey()).append(": ").append(f.getValue());
                    first = false;
                }
                sb.append(")");
            }
            return sb.toString();
        } catch (RuntimeException e) {
            return "API error " + status;
        }
    }

    // ---------- converting between Expense and JSON ----------

    private static String toJson(Expense e) {
        return "{\"expenseId\":" + e.getExpenseId()
                + ",\"amount\":" + e.getAmount()
                + ",\"category\":" + Json.quote(e.getCategory())
                + ",\"date\":" + Json.quote(e.getDate())
                + ",\"description\":" + Json.quote(e.getDescription()) + "}";
    }

    private static Expense toExpense(Object json) {
        Map<?, ?> m = (Map<?, ?>) json;
        return new Expense(
                (int) number(m.get("expenseId")),
                number(m.get("amount")),
                (String) m.get("category"),
                (String) m.get("date"),
                (String) m.get("description"));
    }

    private static double number(Object value) {
        return value == null ? 0 : ((Number) value).doubleValue();
    }

    private static String message(Object answer) {
        return answer instanceof Map ? String.valueOf(((Map<?, ?>) answer).get("message")) : "Done";
    }
}
