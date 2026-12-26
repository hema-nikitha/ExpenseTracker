"""Expense Tracker – Streamlit dashboard.

Run:  streamlit run app.py
The Spring Boot API must be running first (http://localhost:8080).
"""
import streamlit as st

from views import add_expense, assistant, backup, dashboard, expenses, login, reports
from views.common import logout

st.set_page_config(page_title="Expense Tracker", page_icon="💰", layout="wide")

# Not logged in yet -> show only the login page
if not st.session_state.get("token"):
    login.render()
    st.stop()

# Logged in -> sidebar menu
PAGES = {
    "Dashboard": dashboard.render,
    "Expenses": expenses.render,
    "Add Expense": add_expense.render,
    "Reports": reports.render,
    "Backup & Restore": backup.render,
    "AI Assistant": assistant.render,
}

with st.sidebar:
    st.title("💰 Expense Tracker")
    st.write(f"Logged in as **{st.session_state.username}** ({st.session_state.role})")
    page = st.radio("Menu", list(PAGES.keys()), label_visibility="collapsed")
    if st.button("Logout"):
        logout()
        st.rerun()

PAGES[page]()
