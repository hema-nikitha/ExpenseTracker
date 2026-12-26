package com.hema.expensetracker;

import com.hema.expensetracker.repository.FileHandler;
import com.hema.expensetracker.repository.UserFileHandler;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.nio.file.Path;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Tests every API through real HTTP calls (MockMvc), including JWT login, in a temporary data folder
@SpringBootTest
@AutoConfigureMockMvc
class ExpenseApiTest {

    @TempDir
    static Path tempDir;

    // Use a temporary folder, so tests never touch your real data
    @DynamicPropertySource
    static void dataDir(DynamicPropertyRegistry registry) {
        registry.add("expense.data-dir", () -> tempDir.toString());
    }

    @Autowired
    private MockMvc mvc;

    @Autowired
    private FileHandler fileHandler;

    @Autowired
    private UserFileHandler userFileHandler;

    private String token;   // token of the first user (ADMIN)

    @BeforeEach
    void setUp() throws Exception {
        fileHandler.saveAll(List.of());       // empty expenses
        userFileHandler.saveAll(List.of());   // empty users
        token = register("hema", "secret123");   // first user -> ADMIN
    }

    // ---------- helpers ----------

    private String register(String username, String password) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    private String bearer() {
        return "Bearer " + token;
    }

    private void add(int id, double amount, String category, String date) throws Exception {
        mvc.perform(post("/api/expenses").header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(id, amount, category, date, "Test")))
                .andExpect(status().isCreated());
    }

    private String json(int id, double amount, String category, String date, String description) {
        return "{\"expenseId\":" + id + ",\"amount\":" + amount + ",\"category\":\"" + category
                + "\",\"date\":\"" + date + "\",\"description\":\"" + description + "\"}";
    }

    // ---------- auth tests ----------

    @Test
    void firstUserIsAdminAndCanLogin() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"hema\",\"password\":\"secret123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"hema\",\"password\":\"wrong-pass\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Wrong username or password"));
    }

    @Test
    void duplicateUsernameReturns409() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"hema\",\"password\":\"another1\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void noTokenReturns401() throws Exception {
        mvc.perform(get("/api/expenses")).andExpect(status().isUnauthorized());
    }

    @Test
    void badTokenReturns401() throws Exception {
        mvc.perform(get("/api/expenses").header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void normalUserCannotRestore() throws Exception {
        String userToken = register("ravi", "secret456");   // second user -> USER
        mvc.perform(post("/api/expenses/restore").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isForbidden());
    }

    // ---------- expense tests ----------

    @Test
    void addAndGetExpense() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");

        mvc.perform(get("/api/expenses/101").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.category").value("Food"))
                .andExpect(jsonPath("$.amount").value(250.0));
    }

    @Test
    void getAllExpenses() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");
        add(102, 100.0, "Travel", "2026-12-10");

        mvc.perform(get("/api/expenses").header("Authorization", bearer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)));
    }

    @Test
    void duplicateIdReturns409() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");

        mvc.perform(post("/api/expenses").header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(101, 50.0, "Food", "2026-12-06", "Again")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Expense ID already exists: 101"));
    }

    @Test
    void invalidDataReturns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/expenses").header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(0, -5.0, "", "20-12-2026", "Bad")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.expenseId").exists())
                .andExpect(jsonPath("$.fieldErrors.amount").exists())
                .andExpect(jsonPath("$.fieldErrors.category").exists())
                .andExpect(jsonPath("$.fieldErrors.date").exists());
    }

    @Test
    void notRealDateReturns400() throws Exception {
        mvc.perform(post("/api/expenses").header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(101, 10.0, "Food", "2026-02-30", "Bad date")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void missingExpenseReturns404() throws Exception {
        mvc.perform(get("/api/expenses/999").header("Authorization", bearer()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Expense not found with ID: 999"));
    }

    @Test
    void updateExpense() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");

        mvc.perform(put("/api/expenses/101").header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(101, 300.0, "Food", "2026-12-05", "Dinner")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.amount").value(300.0));

        mvc.perform(put("/api/expenses/999").header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json(999, 300.0, "Food", "2026-12-05", "Dinner")))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteExpense() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");

        mvc.perform(delete("/api/expenses/101").header("Authorization", bearer())).andExpect(status().isNoContent());
        mvc.perform(get("/api/expenses/101").header("Authorization", bearer())).andExpect(status().isNotFound());
        mvc.perform(delete("/api/expenses/101").header("Authorization", bearer())).andExpect(status().isNotFound());
    }

    @Test
    void totalAndReports() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");
        add(102, 100.0, "Travel", "2026-12-10");
        add(103, 500.0, "Shopping", "2026-11-15");
        add(104, 300.0, "Food", "2026-12-18");

        mvc.perform(get("/api/expenses/total").header("Authorization", bearer()))
                .andExpect(jsonPath("$.count").value(4))
                .andExpect(jsonPath("$.total").value(1150.0));

        mvc.perform(get("/api/expenses/reports/monthly").header("Authorization", bearer())
                        .param("year", "2026").param("month", "12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(650.0))
                .andExpect(jsonPath("$.byCategory.Food").value(550.0));

        mvc.perform(get("/api/expenses/reports/monthly").header("Authorization", bearer())
                        .param("year", "2026").param("month", "13"))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/expenses/reports/category").header("Authorization", bearer()))
                .andExpect(jsonPath("$.highestCategory").value("Food"))
                .andExpect(jsonPath("$.overall").value(1150.0));
    }

    @Test
    void backupAndRestoreAsAdmin() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");
        mvc.perform(post("/api/expenses/backup").header("Authorization", bearer())).andExpect(status().isOk());

        add(102, 100.0, "Travel", "2026-12-10");
        mvc.perform(get("/api/expenses").header("Authorization", bearer())).andExpect(jsonPath("$", hasSize(2)));

        mvc.perform(post("/api/expenses/restore").header("Authorization", bearer())).andExpect(status().isOk());
        mvc.perform(get("/api/expenses").header("Authorization", bearer())).andExpect(jsonPath("$", hasSize(1)));
    }

    @Test
    void badIdInUrlReturns400() throws Exception {
        mvc.perform(get("/api/expenses/abc").header("Authorization", bearer())).andExpect(status().isBadRequest());
    }

    @Test
    void adminCanImportAndItReplacesEverything() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");
        String list = "[" + json(201, 60.0, "Food", "2026-12-20", "Tea") + ","
                + json(202, 500.0, "Shopping", "2026-12-21", "Shoes") + "]";
        mvc.perform(post("/api/expenses/import").header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(list))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Imported 2 expenses"));
        mvc.perform(get("/api/expenses").header("Authorization", bearer()))
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].expenseId").value(201));
    }

    @Test
    void importWithBadRecordChangesNothing() throws Exception {
        add(101, 250.0, "Food", "2026-12-05");
        String list = "[" + json(201, 60.0, "Food", "2026-12-20", "Tea") + ","
                + json(201, 70.0, "Food", "2026-02-30", "Coffee") + "]";
        mvc.perform(post("/api/expenses/import").header("Authorization", bearer())
                        .contentType(MediaType.APPLICATION_JSON).content(list))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/expenses").header("Authorization", bearer()))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].expenseId").value(101));
    }

    @Test
    void normalUserCannotImport() throws Exception {
        String userToken = register("ravi", "secret456");
        mvc.perform(post("/api/expenses/import").header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON).content("[]"))
                .andExpect(status().isForbidden());
    }
}
