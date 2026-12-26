# Expense Tracker – Streamlit Dashboard

A web dashboard for the Expense Tracker. It talks to the Spring Boot
REST API (`ExpenseTrackerApi`) with the `requests` library and logs in with JWT.

```
Streamlit (app.py) --requests + JWT token--> Spring Boot API --> expenses.txt
```

## Pages
| Page | What it does |
|---|---|
| Login / Register | Get a JWT token (the first account becomes ADMIN) |
| Dashboard | Total spent, number of expenses, top category, charts by category and by month, latest 5 |
| Expenses | Table of all expenses, filter by category or text, edit or delete one |
| Add Expense | Form to add a new expense (suggests the next free ID) |
| Reports | Monthly report and category report from the API |
| Backup & Restore | Backup for everyone, restore for ADMIN only |

## Files
| File | What it does |
|---|---|
| `app.py` | Starting point: shows login, then the sidebar menu |
| `api_client.py` | All calls to the Spring Boot API (one method per API) |
| `views/login.py` | Login and register forms |
| `views/dashboard.py` | Totals and charts |
| `views/expenses.py` | Table, filters, edit and delete |
| `views/add_expense.py` | Add form |
| `views/reports.py` | Monthly and category reports |
| `views/backup.py` | Backup and restore |
| `views/common.py` | Shared helpers (error messages, logout, table format) |

## Run
1. Start the Spring Boot API first (run `ExpenseTrackerApiApplication` in IntelliJ).
2. In a terminal, inside this folder:
   ```
   pip install -r requirements.txt
   streamlit run app.py
   ```
3. Your browser opens http://localhost:8501. Register or log in.

The API address is `http://localhost:8080` by default. To change it:
```
set API_BASE_URL=http://my-server:8080      (Windows)
export API_BASE_URL=http://my-server:8080   (Mac/Linux)
```
