"""Backup for everyone, restore for ADMIN only."""
import streamlit as st

from api_client import ApiError
from views.common import client, show_error


def render():
    st.header("Backup & Restore")

    st.subheader("Backup")
    st.write("Saves a copy of all expenses to backup.txt.")
    if st.button("Create backup", type="primary"):
        try:
            st.success(client().backup()["message"])
        except ApiError as e:
            show_error(e)

    st.subheader("Restore")
    if st.session_state.get("role") != "ADMIN":
        st.info("Only an ADMIN can restore a backup.")
        return
    st.write("Replaces all current expenses with the last backup.")
    sure = st.checkbox("I understand that current expenses will be replaced")
    if st.button("Restore from backup", disabled=not sure):
        try:
            st.success(client().restore()["message"])
        except ApiError as e:
            show_error(e)
