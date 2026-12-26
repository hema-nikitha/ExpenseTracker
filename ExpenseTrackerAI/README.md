# Expense Tracker AI (MCP Server + RAG + Ollama)

Ask questions about your expenses in plain English. Everything runs on your laptop.

## Parts
| File | What it does |
|---|---|
| `config.py` | All settings (API URL, Ollama URL, model names). Change with environment variables. |
| `expense_api.py` | Calls the Spring Boot API with your JWT token. |
| `rag.py` | RAG: turns each expense into a vector with `nomic-embed-text` and finds expenses close in meaning to the question. Vectors are cached in `rag_index.json`. |
| `mcp_server.py` | MCP server with 9 tools: list_expenses, get_expense, get_total, monthly_report, category_report, search_expenses (RAG), add_expense, update_expense, delete_expense. |
| `assistant.py` | MCP client + Ollama (`llama3.2:3b`). Gets RAG context, gives the tools to the model, runs the tools it asks for, returns the answer. |
| `chat.py` | Chat in the terminal. |

Flow: **Question → RAG search → Ollama → (MCP tool → Spring Boot API → file) → Answer**

## Setup (once)
```
cd C:\Users\heman\IdeaProjects\ExpenseTracker\ExpenseTrackerAI
pip install -r requirements.txt
ollama pull llama3.2:3b
ollama pull nomic-embed-text
```

## Run
1. Start Ollama (the Ollama app, or `ollama serve`).
2. Start the Spring Boot API (port 8080).
3. Either:
   - **Streamlit:** run the Streamlit app and open the **AI Assistant** page (it uses your login token), or
   - **Terminal:**
     ```
     set EXPENSE_API_USERNAME=hema
     set EXPENSE_API_PASSWORD=your-password
     python chat.py
     ```

## Use the MCP server in Claude Desktop (optional)
Add this to `claude_desktop_config.json`:
```json
{
  "mcpServers": {
    "expense-tracker": {
      "command": "python",
      "args": ["C:/Users/heman/IdeaProjects/ExpenseTracker/ExpenseTrackerAI/mcp_server.py"],
      "env": { "EXPENSE_API_USERNAME": "hema", "EXPENSE_API_PASSWORD": "your-password" }
    }
  }
}
```

## Safety
- In Streamlit, the AI can only **read** unless you turn on "Let the AI add or change expenses".
- Set `EXPENSE_ALLOW_CHANGES=false` to make the MCP server read-only.
- Don't push your password or `rag_index.json` to GitHub (it's in `.gitignore`).
