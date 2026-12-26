"""See all expenses, filter them, and edit or delete one."""
import datetime as dt

import streamlit as st

from api_client import ApiError
from views.common import client, expenses_frame, rupees, show_error


def render():
    st.header("Expenses")
    try:
        expenses = client().list_expenses()
    except ApiError as e:
        show_error(e)
        return

    if not expenses:
        st.info("No expenses yet.")
        return

    df = expenses_frame(expenses)

    # ---------- filters ----------
    with st.expander("Filter", expanded=False):
        categories = sorted(df["Category"].unique())
        chosen = st.multiselect("Category", categories)
        text = st.text_input("Search description")
    if chosen:
        df = df[df["Category"].isin(chosen)]
    if text:
        df = df[df["Description"].str.contains(text, case=False, na=False)]

    st.caption(f"{len(df)} expenses · {rupees(df['Amount (Rs.)'].sum())}")
    st.dataframe(df.sort_values("Date", ascending=False), hide_index=True, width="stretch")

    # ---------- edit or delete one ----------
    st.subheader("Edit or delete")
    ids = [e["expenseId"] for e in expenses]
    selected_id = st.selectbox("Choose an expense ID", ids)
    current = next(e for e in expenses if e["expenseId"] == selected_id)

    with st.form("edit_form"):
        amount = st.number_input("Amount (Rs.)", min_value=0.0, value=float(current["amount"]), step=10.0)
        category = st.text_input("Category", value=current["category"])
        try:
            date_value = dt.date.fromisoformat(current["date"])
        except ValueError:
            date_value = dt.date.today()
        date = st.date_input("Date", value=date_value)
        description = st.text_input("Description", value=current["description"])
        save, delete = st.columns(2)
        save_clicked = save.form_submit_button("Save changes", type="primary")
        delete_clicked = delete.form_submit_button("Delete this expense")

    if save_clicked:
        try:
            client().update_expense(selected_id, {
                "expenseId": selected_id, "amount": amount, "category": category,
                "date": date.isoformat(), "description": description})
            st.success(f"Expense {selected_id} updated.")
            st.rerun()
        except ApiError as e:
            show_error(e)

    if delete_clicked:
        st.session_state.confirm_delete = selected_id

    if st.session_state.get("confirm_delete") == selected_id:
        st.warning(f"Delete expense {selected_id}? This cannot be undone.")
        yes, no = st.columns(2)
        if yes.button("Yes, delete", type="primary"):
            try:
                client().delete_expense(selected_id)
                st.session_state.pop("confirm_delete", None)
                st.success(f"Expense {selected_id} deleted.")
                st.rerun()
            except ApiError as e:
                show_error(e)
        if no.button("Cancel"):
            st.session_state.pop("confirm_delete", None)
            st.rerun()
