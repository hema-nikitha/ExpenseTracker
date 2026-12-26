"""MCP server: gives any AI agent (Ollama assistant, Claude Desktop, ...) tools to use the Expense Tracker.

Every tool calls the Spring Boot REST API. The server talks over stdio.
Run it alone to test:   python mcp_server.py
Login: set EXPENSE_API_TOKEN, or EXPENSE_API_USERNAME + EXPENSE_API_PASSWORD.
"""
import datetime as dt
import functools
import os

from mcp.server.mcpserver import MCPServer
from mcp.server.mcpserver.exceptions import ToolError

import config
from expense_api import ExpenseApi, ExpenseApiError
from rag import ExpenseRAG, expense_to_text

server = MCPServer(
    name="expense-tracker",
    instructions="Tools for a personal expense tracker. Amounts are in Indian Rupees (Rs.). "
                 "Dates use yyyy-MM-dd.")

api = ExpenseApi(token=config.API_TOKEN, username=config.API_USERNAME, password=config.API_PASSWORD)
rag = ExpenseRAG()

# Set EXPENSE_ALLOW_CHANGES=false to give the AI read-only access
ALLOW_CHANGES = os.getenv("EXPENSE_ALLOW_CHANGES", "true").lower() == "true"


def friendly_errors(func):
    """Send the API's own error message (e.g. '404 Expense not found') back to the AI."""
    @functools.wraps(func)
    def wrapper(*args, **kwargs):
        try:
            return func(*args, **kwargs)
        except (ExpenseApiError, RuntimeError) as e:
            raise ToolError(str(e)) from e
    return wrapper


def _lines(expenses):
    return "\n".join(expense_to_text(e) for e in expenses) or "No expenses found."


# ---------------- read tools ----------------

@server.tool()
@friendly_errors
def list_expenses() -> str:
    """List every expense (ID, date, amount, category, description)."""
    return _lines(api.request("GET", "/api/expenses"))


@server.tool()
@friendly_errors
def get_expense(expense_id: int) -> str:
    """Get one expense by its ID."""
    return expense_to_text(api.request("GET", f"/api/expenses/{expense_id}"))


@server.tool()
@friendly_errors
def get_total() -> str:
    """Total amount spent on all expenses, and how many expenses there are."""
    t = api.request("GET", "/api/expenses/total")
    return f"{t['count']} expenses, total Rs. {t['total']:.2f}"


@server.tool()
@friendly_errors
def monthly_report(year: int, month: int) -> str:
    """Total spent in one month (month is 1-12), with a breakdown by category."""
    r = api.request("GET", "/api/expenses/reports/monthly", params={"year": year, "month": month})
    parts = ", ".join(f"{k}: Rs. {v:.2f}" for k, v in r["byCategory"].items()) or "no expenses"
    return f"{r['month']}: {r['count']} expenses, total Rs. {r['total']:.2f} ({parts})"


@server.tool()
@friendly_errors
def category_report() -> str:
    """Total spent per category (all time), and the highest spending category."""
    r = api.request("GET", "/api/expenses/reports/category")
    if not r["totals"]:
        return "No expenses yet."
    parts = ", ".join(f"{k}: Rs. {v:.2f}" for k, v in sorted(r["totals"].items(), key=lambda kv: -kv[1]))
    return f"{parts}. Overall Rs. {r['overall']:.2f}. Highest: {r['highestCategory']}."


@server.tool()
@friendly_errors
def search_expenses(query: str, top_k: int = 5) -> str:
    """Find expenses related to a question by meaning (RAG), e.g. 'snacks', 'cab rides', 'medical'."""
    hits = rag.search(query, api.request("GET", "/api/expenses"), top_k)
    return "\n".join(f"[{h['score']}] {h['text']}" for h in hits) or "No expenses found."


# ---------------- change tools ----------------

if ALLOW_CHANGES:

    @server.tool()
    @friendly_errors
    def add_expense(amount: float, category: str, description: str, date: str = "", expense_id: int = 0) -> str:
        """Add a new expense. date is yyyy-MM-dd (empty = today). expense_id 0 = next free ID."""
        if not expense_id:
            existing = api.request("GET", "/api/expenses")
            expense_id = max((e["expenseId"] for e in existing), default=0) + 1
        body = {"expenseId": expense_id, "amount": amount, "category": category,
                "date": date or dt.date.today().isoformat(), "description": description}
        return "Added: " + expense_to_text(api.request("POST", "/api/expenses", json=body))

    @server.tool()
    @friendly_errors
    def update_expense(expense_id: int, amount: float, category: str, date: str, description: str) -> str:
        """Replace all details of an existing expense."""
        body = {"expenseId": expense_id, "amount": amount, "category": category,
                "date": date, "description": description}
        return "Updated: " + expense_to_text(api.request("PUT", f"/api/expenses/{expense_id}", json=body))

    @server.tool()
    @friendly_errors
    def delete_expense(expense_id: int) -> str:
        """Delete an expense by its ID. Only use this when the user clearly asked to delete it."""
        api.request("DELETE", f"/api/expenses/{expense_id}")
        return f"Deleted expense {expense_id}."


if __name__ == "__main__":
    server.run()   # stdio
