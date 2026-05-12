import streamlit as st
import pandas as pd
import numpy as np

# Set page title and icon
st.set_page_config(page_title="Loan Experience Hub",
                   page_icon="💼", layout="wide")

# App styling
st.markdown(
    """
    <style>
    .css-18ni7ap.e8zbici2 {
        background-color: #f2f7ff;
    }
    .stButton>button {
        background-color: #0047ab;
        color: white;
    }
    .stTextInput>div>div>input,
    .stNumberInput>div>div>input {
        border-radius: 10px;
        padding: 12px;
    }
    .stMetric {
        background: white;
        border-radius: 18px;
        box-shadow: 0 10px 30px rgba(0, 0, 0, 0.08);
    }
    .stSidebar {
        background-color: #ffffff;
        border-radius: 16px;
        padding: 18px;
    }
    """,
    unsafe_allow_html=True,
)

st.title("🏠 Loan Experience Dashboard")
st.markdown(
    "Use this simulator to plan a real-world loan scenario: mortgage, auto loan, personal loan, or business financing. "
    "See monthly costs, total interest, and how extra payments accelerate your payoff."
)

# Sidebar: loan profile and inputs
with st.sidebar:
    st.header("Build Your Loan Scenario")
    loan_type = st.selectbox(
        "Loan Type",
        ["Mortgage", "Auto Loan", "Personal Loan", "Small Business Loan"],
    )
    principal = st.number_input(
        "Loan Amount ($)", min_value=500.0, value=250000.0 if loan_type == "Mortgage" else 30000.0, step=500.0
    )
    interest_rate = st.number_input(
        "Annual Interest Rate (%)", min_value=0.1, value=4.25 if loan_type == "Mortgage" else 7.5, step=0.05
    )
    years = st.number_input(
        "Term (Years)", min_value=1, value=30 if loan_type == "Mortgage" else 5, step=1
    )
    credit_score = st.selectbox(
        "Credit Score Range",
        ["Excellent (750+)", "Good (700-749)",
         "Fair (650-699)", "Poor (<650)"],
    )
    extra_payment = st.number_input(
        "Extra Monthly Payment ($)", min_value=0.0, value=0.0, step=25.0
    )
    st.markdown("---")
    st.write("**Real-World Context**")
    st.write(
        "Select your loan type and adjust the loan amount, interest rate, and term to model a real financial decision. "
        "This tool shows your monthly budget impact and the total cost of borrowing."
    )

# Scenario narrative
st.subheader(f"Scenario: {loan_type} for ${principal:,.0f}")
st.write(
    f"You are taking a {loan_type.lower()} of ${principal:,.0f} over {years} years at {interest_rate:.2f}% APR. "
    f"With your current credit profile ({credit_score}), this estimate reflects a practical payment schedule."
)

# Core calculations
monthly_rate = (interest_rate / 100) / 12
total_months = int(years * 12)

if monthly_rate > 0:
    monthly_payment = (principal * monthly_rate) / \
        (1 - (1 + monthly_rate) ** (-total_months))
else:
    monthly_payment = principal / total_months
monthly_payment_with_extra = monthly_payment + extra_payment

total_payment = monthly_payment * total_months
payment_with_extra_total = monthly_payment_with_extra * total_months

total_interest = total_payment - principal
remaining_months = total_months

# Amortization schedule with optional extra payment
balances = []
interest_paid = []
principal_paid = []
current_balance = principal
scheduled_payment = monthly_payment + extra_payment
for month in range(1, total_months + 1):
    interest = current_balance * monthly_rate
    principal_paid_amount = scheduled_payment - interest
    if principal_paid_amount > current_balance:
        principal_paid_amount = current_balance
    current_balance -= principal_paid_amount
    balances.append(max(current_balance, 0))
    interest_paid.append(interest)
    principal_paid.append(principal_paid_amount)
    if current_balance <= 0:
        remaining_months = month
        break

amortization = pd.DataFrame(
    {
        "Month": list(range(1, len(balances) + 1)),
        "Payment": [monthly_payment_with_extra] * len(balances),
        "Interest": interest_paid,
        "Principal": principal_paid,
        "Balance": balances,
    }
)

# Results cards
col1, col2, col3, col4 = st.columns(4)
col1.metric("Monthly Payment", f"${monthly_payment:,.2f}")
col2.metric("Monthly with Extra", f"${monthly_payment_with_extra:,.2f}")
col3.metric("Total Interest", f"${total_interest:,.2f}")
col4.metric("Estimated Payoff",
            f"{remaining_months // 12} yrs {remaining_months % 12} mos")

st.divider()

# Visual layout with charts and schedule
left, right = st.columns((2, 1))
with left:
    st.subheader("Payment Projection")
    chart_frame = pd.DataFrame(
        {
            "Month": amortization["Month"],
            "Remaining Balance": amortization["Balance"],
            "Total Interest Paid": amortization["Interest"].cumsum(),
        }
    )
    st.line_chart(chart_frame.set_index("Month"))

    st.subheader("Amortization Details")
    with st.expander("View amortization schedule"):
        st.dataframe(amortization.head(20), use_container_width=True)

with right:
    st.subheader("Loan Breakdown")
    breakdown = pd.DataFrame(
        {
            "Category": ["Principal", "Interest"],
            "Amount": [principal, total_interest],
        }
    )
    st.bar_chart(data=breakdown, x="Category", y="Amount")

    st.markdown("**Loan Highlights**")
    st.write(f"- Loan type: **{loan_type}**")
    st.write(f"- Credit profile: **{credit_score}**")
    st.write(f"- Term length: **{years} years**")
    st.write(f"- Extra monthly payment: **${extra_payment:.2f}**")
    if extra_payment > 0:
        months_saved = total_months - remaining_months
        st.success(
            f"By adding ${extra_payment:.2f} each month, you could pay off the loan {months_saved} months sooner."
        )
    st.info(
        "Real-world note: Small extra payments reduce interest over time and improve long-term cashflow. "
        "Use this projection when planning your budget."
    )

st.divider()
st.subheader("What this means for you")
st.write(
    "This dashboard helps you compare real loan options in a modern browser interface. "
    "It is designed to feel like a practical financial planning tool rather than a calculator alone."
)

st.markdown(
    "#### Try these ideas:\n"
    "- Increase your extra monthly payment to see how many years you shave off your loan.\n"
    "- Compare loan types and term lengths to match your personal goals.\n"
    "- Use the schedule to plan when your balance will drop below key milestones."
)
