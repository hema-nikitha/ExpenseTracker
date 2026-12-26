"""Login and register page (no token needed)."""
import streamlit as st

from api_client import ApiClient, ApiError
from views.common import show_error


def _save_session(auth):
    st.session_state.token = auth["token"]
    st.session_state.username = auth["username"]
    st.session_state.role = auth["role"]


def render():
    st.title("💰 Expense Tracker")
    st.write("Log in to see and manage your expenses.")

    login_tab, register_tab = st.tabs(["Login", "Register"])

    with login_tab:
        with st.form("login_form"):
            username = st.text_input("Username")
            password = st.text_input("Password", type="password")
            submitted = st.form_submit_button("Login", type="primary")
        if submitted:
            try:
                _save_session(ApiClient().login(username, password))
                st.rerun()
            except ApiError as e:
                show_error(e)

    with register_tab:
        st.caption("The first account ever created becomes ADMIN.")
        with st.form("register_form"):
            new_user = st.text_input("Choose a username", help="3-20 letters, digits or _")
            new_pass = st.text_input("Choose a password", type="password", help="At least 6 characters")
            created = st.form_submit_button("Create account", type="primary")
        if created:
            try:
                _save_session(ApiClient().register(new_user, new_pass))
                st.rerun()
            except ApiError as e:
                show_error(e)
