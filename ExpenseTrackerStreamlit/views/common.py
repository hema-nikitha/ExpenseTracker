"""Small helpers shared by all pages."""
import pandas as pd
import streamlit as st

from api_client import ApiClient, ApiError


def client():
    """An ApiClient that carries the logged-in user's token."""
    return ApiClient(token=st.session_state.get("token"))


def show_error(error: ApiError):
    """Show an API error nicely. A 401 means the token expired: log out."""
    if error.status == 401 and st.session_state.get("token"):
        logout()
        st.error("Your session expired. Please log in again.")
        st.stop()
    st.error(error.message)
    for field, message in error.field_errors.items():
        st.caption(f"• {field}: {message}")


def logout():
    for key in ("token", "username", "role", "chat"):
        st.session_state.pop(key, None)


def expenses_frame(expenses):
    """Turn the list from the API into a table with nice column names."""
    df = pd.DataFrame(expenses, columns=["expenseId", "amount", "category", "date", "description"])
    df = df.rename(columns={"expenseId": "ID", "amount": "Amount (Rs.)", "category": "Category",
                            "date": "Date", "description": "Description"})
    if not df.empty:
        df["Date"] = pd.to_datetime(df["Date"], errors="coerce").dt.date
    return df


def rupees(value):
    return f"Rs. {value:,.2f}"
