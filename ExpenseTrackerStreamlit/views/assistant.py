"""AI Assistant page: chat with your expenses (Ollama + MCP + RAG)."""
import os
import sys

import streamlit as st

# The AI code lives in the ExpenseTrackerAI folder next to this project
AI_DIR = os.getenv("EXPENSE_AI_DIR",
                   os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "..", "ExpenseTrackerAI"))
AI_DIR = os.path.abspath(AI_DIR)
if AI_DIR not in sys.path:
    sys.path.insert(0, AI_DIR)

EXAMPLES = [
    "How much did I spend this month?",
    "Which category do I spend the most on?",
    "Show my food expenses",
    "Add 60 rupees for tea today",
]


def render():
    st.header("AI Assistant")
    st.caption("Ask about your expenses in plain English. Runs on your laptop with Ollama (llama3.2).")

    try:
        from assistant import ask
    except ImportError as e:
        st.error(f"Could not load the AI code from {AI_DIR}: {e}")
        st.info("Check that the ExpenseTrackerAI folder is next to this project and run: "
                "pip install -r ../ExpenseTrackerAI/requirements.txt")
        return

    allow_changes = st.toggle("Let the AI add or change expenses", value=False,
                              help="Off = the AI can only read your expenses.")

    if "chat" not in st.session_state:
        st.session_state.chat = []

    for msg in st.session_state.chat:
        with st.chat_message(msg["role"]):
            st.markdown(msg["content"])
            if msg.get("tools"):
                with st.expander("Tools used"):
                    for t in msg["tools"]:
                        st.code(f"{t['tool']}({t['arguments']})\n→ {t['result']}", language="text")

    if not st.session_state.chat:
        st.write("Try asking:")
        for ex in EXAMPLES:
            st.caption(f"• {ex}")

    question = st.chat_input("Ask about your expenses...")
    if question:
        st.session_state.chat.append({"role": "user", "content": question})
        with st.chat_message("user"):
            st.markdown(question)
        with st.chat_message("assistant"):
            with st.spinner("Thinking..."):
                history = [{"role": m["role"], "content": m["content"]} for m in st.session_state.chat[:-1]][-10:]
                try:
                    result = ask(question, history, token=st.session_state.get("token"),
                                 allow_changes=allow_changes)
                    answer, tools = result["answer"] or "(no answer)", result["tools_used"]
                except Exception as e:
                    answer, tools = f"Sorry, something went wrong: {e}", []
            st.markdown(answer)
            if tools:
                with st.expander("Tools used"):
                    for t in tools:
                        st.code(f"{t['tool']}({t['arguments']})\n→ {t['result']}", language="text")
        st.session_state.chat.append({"role": "assistant", "content": answer, "tools": tools})

    if st.session_state.chat and st.button("Clear chat"):
        st.session_state.chat = []
        st.rerun()
