"""Form to add a new expense."""
import datetime as dt

import streamlit as st

from api_client import ApiError
from views.common import client, show_error

COMMON_CATEGORIES = ["Food", "Travel", "Shopping", "Bills", "Health", "Entertainment", "Other"]


def _next_id():
    """Suggest the next free ID (highest ID + 1)."""
    try:
        expenses = client().list_expenses()
    except ApiError:
        return 1
    return max((e["expenseId"] for e in expenses), default=0) + 1


def render():
    st.header("Add Expense")
    with st.form("add_form", clear_on_submit=True):
        expense_id = st.number_input("Expense ID", min_value=1, value=_next_id(), step=1)
        amount = st.number_input("Amount (Rs.)", min_value=0.0, value=0.0, step=10.0)
        pick = st.selectbox("Category", COMMON_CATEGORIES)
        custom = st.text_input("Or type a new category (optional)")
        date = st.date_input("Date", value=dt.date.today())
        description = st.text_input("Description")
        submitted = st.form_submit_button("Add expense", type="primary")

    if submitted:
        expense = {
            "expenseId": int(expense_id),
            "amount": amount,
            "category": custom.strip() or pick,
            "date": date.isoformat(),
            "description": description,
        }
        try:
            saved = client().add_expense(expense)
            st.success(f"Added expense {saved['expenseId']}: Rs. {saved['amount']:,.2f} for {saved['category']}.")
        except ApiError as e:
            show_error(e)
