"""Monthly and category-wise reports from the API."""
import datetime as dt

import pandas as pd
import streamlit as st

from api_client import ApiError
from views.common import client, rupees, show_error

MONTHS = ["January", "February", "March", "April", "May", "June",
          "July", "August", "September", "October", "November", "December"]


def render():
    st.header("Reports")
    monthly_tab, category_tab = st.tabs(["Monthly report", "Category report"])

    with monthly_tab:
        today = dt.date.today()
        c1, c2 = st.columns(2)
        year = c1.number_input("Year", min_value=2000, max_value=2100, value=today.year, step=1)
        month_name = c2.selectbox("Month", MONTHS, index=today.month - 1)
        try:
            report = client().monthly_report(int(year), MONTHS.index(month_name) + 1)
        except ApiError as e:
            show_error(e)
        else:
            m1, m2 = st.columns(2)
            m1.metric(f"Total for {month_name} {int(year)}", rupees(report["total"]))
            m2.metric("Expenses", report["count"])
            if report["byCategory"]:
                st.bar_chart(pd.Series(report["byCategory"], name="Amount (Rs.)"))
            else:
                st.info("No expenses in this month.")

    with category_tab:
        try:
            report = client().category_report()
        except ApiError as e:
            show_error(e)
        else:
            if not report["totals"]:
                st.info("No expenses yet.")
            else:
                st.metric("Overall", rupees(report["overall"]))
                st.write(f"Highest spending: **{report['highestCategory']}**")
                table = pd.DataFrame(
                    [{"Category": k, "Amount (Rs.)": v, "Share": f"{v / report['overall']:.0%}"}
                     for k, v in sorted(report["totals"].items(), key=lambda kv: -kv[1])])
                st.dataframe(table, hide_index=True, width="stretch")
