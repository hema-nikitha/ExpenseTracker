"""Dashboard: totals and charts for all expenses."""
import pandas as pd
import streamlit as st

from api_client import ApiError
from views.common import client, expenses_frame, rupees, show_error


def render():
    st.header("Dashboard")
    try:
        expenses = client().list_expenses()
        total = client().total()
        categories = client().category_report()
    except ApiError as e:
        show_error(e)
        return

    if not expenses:
        st.info("No expenses yet. Add your first one from **Add Expense**.")
        return

    col1, col2, col3 = st.columns(3)
    col1.metric("Total spent", rupees(total["total"]))
    col2.metric("Expenses", total["count"])
    top = categories["highestCategory"]
    col3.metric("Top category", top or "-")
    if top:
        col3.caption(rupees(categories["totals"][top]))

    df = expenses_frame(expenses)

    left, right = st.columns(2)
    with left:
        st.subheader("By category")
        by_cat = pd.Series(categories["totals"], name="Amount (Rs.)").sort_values(ascending=False)
        st.bar_chart(by_cat, horizontal=True)
    with right:
        st.subheader("By month")
        months = df.dropna(subset=["Date"]).copy()
        months["Month"] = pd.to_datetime(months["Date"]).dt.to_period("M").astype(str)
        by_month = months.groupby("Month")["Amount (Rs.)"].sum()
        st.bar_chart(by_month)

    st.subheader("Latest expenses")
    latest = df.sort_values("Date", ascending=False).head(5)
    st.dataframe(latest, hide_index=True, width="stretch")
