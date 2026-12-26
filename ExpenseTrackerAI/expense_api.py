"""Small client for the Spring Boot Expense Tracker API (used by the MCP server)."""
import requests

import config


class ExpenseApiError(Exception):
    pass


class ExpenseApi:
    def __init__(self, token=None, username=None, password=None, base_url=config.API_URL):
        self.base_url = base_url
        self.token = token
        self.username = username
        self.password = password

    def _login(self):
        if not (self.username and self.password):
            raise ExpenseApiError("No token and no username/password given. "
                                  "Set EXPENSE_API_TOKEN, or EXPENSE_API_USERNAME and EXPENSE_API_PASSWORD.")
        r = requests.post(f"{self.base_url}/api/auth/login",
                          json={"username": self.username, "password": self.password}, timeout=10)
        if not r.ok:
            raise ExpenseApiError(f"Login failed: {self._message(r)}")
        self.token = r.json()["token"]

    def request(self, method, path, json=None, params=None):
        if not self.token:
            self._login()
        try:
            r = requests.request(method, self.base_url + path, json=json, params=params,
                                 headers={"Authorization": f"Bearer {self.token}"}, timeout=15)
            if r.status_code == 401 and self.username and self.password:   # token expired: log in again once
                self._login()
                r = requests.request(method, self.base_url + path, json=json, params=params,
                                     headers={"Authorization": f"Bearer {self.token}"}, timeout=15)
        except requests.exceptions.ConnectionError:
            raise ExpenseApiError(f"Cannot reach the Expense API at {self.base_url}. Is Spring Boot running?")
        if r.status_code == 204:
            return None
        if not r.ok:
            raise ExpenseApiError(self._message(r))
        return r.json()

    @staticmethod
    def _message(response):
        try:
            body = response.json()
            msg = body.get("message", "")
            fields = body.get("fieldErrors") or {}
            if fields:
                msg += " (" + "; ".join(f"{k}: {v}" for k, v in fields.items()) + ")"
            return f"{response.status_code} {msg}".strip()
        except ValueError:
            return f"{response.status_code} {response.text[:200]}"
