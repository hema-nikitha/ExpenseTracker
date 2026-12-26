"""Talks to the Spring Boot Expense Tracker API.

Every function here sends one HTTP request with the `requests` library
and returns the JSON answer. Errors come back as ApiError with the
message the API sent (the same ErrorResponse JSON for every error).
"""
import os

import requests

# Where the Spring Boot API runs. Change it with the API_BASE_URL environment variable.
BASE_URL = os.getenv("API_BASE_URL", "http://localhost:8080").rstrip("/")
TIMEOUT = 10  # seconds


class ApiError(Exception):
    """An error answer from the API (or the API is not running)."""

    def __init__(self, status, message, field_errors=None):
        super().__init__(message)
        self.status = status
        self.message = message
        self.field_errors = field_errors or {}


class ApiClient:
    def __init__(self, token=None, base_url=BASE_URL):
        self.token = token
        self.base_url = base_url

    # ---------- one place that sends every request ----------
    def _request(self, method, path, json=None, params=None):
        headers = {}
        if self.token:
            headers["Authorization"] = f"Bearer {self.token}"
        try:
            response = requests.request(method, self.base_url + path, json=json, params=params,
                                        headers=headers, timeout=TIMEOUT)
        except requests.exceptions.ConnectionError:
            raise ApiError(0, f"Cannot reach the API at {self.base_url}. Is the Spring Boot app running?")
        except requests.exceptions.Timeout:
            raise ApiError(0, "The API took too long to answer.")

        if response.status_code == 204:  # No Content (delete)
            return None
        try:
            body = response.json()
        except ValueError:
            body = None

        if response.ok:
            return body

        message = (body or {}).get("message") or f"Request failed ({response.status_code})"
        field_errors = (body or {}).get("fieldErrors")
        raise ApiError(response.status_code, message, field_errors)

    # ---------- auth ----------
    def register(self, username, password):
        return self._request("POST", "/api/auth/register", json={"username": username, "password": password})

    def login(self, username, password):
        return self._request("POST", "/api/auth/login", json={"username": username, "password": password})

    # ---------- expenses ----------
    def list_expenses(self):
        return self._request("GET", "/api/expenses")

    def get_expense(self, expense_id):
        return self._request("GET", f"/api/expenses/{expense_id}")

    def add_expense(self, expense):
        return self._request("POST", "/api/expenses", json=expense)

    def update_expense(self, expense_id, expense):
        return self._request("PUT", f"/api/expenses/{expense_id}", json=expense)

    def delete_expense(self, expense_id):
        return self._request("DELETE", f"/api/expenses/{expense_id}")

    # ---------- reports ----------
    def total(self):
        return self._request("GET", "/api/expenses/total")

    def monthly_report(self, year, month):
        return self._request("GET", "/api/expenses/reports/monthly", params={"year": year, "month": month})

    def category_report(self):
        return self._request("GET", "/api/expenses/reports/category")

    # ---------- backup ----------
    def backup(self):
        return self._request("POST", "/api/expenses/backup")

    def restore(self):
        return self._request("POST", "/api/expenses/restore")
