"""The AI assistant: Ollama (llama3.2) + MCP tools + RAG context.

Flow for one question:
1. Start the MCP server and connect to it as an MCP client.
2. RAG: ask the MCP tool search_expenses for the expenses closest to the question.
3. Send the question + that context + the MCP tool list to Ollama.
4. If Ollama wants a tool, call it through MCP and send the result back. Repeat (max 5 times).
5. Return Ollama's final answer (and the list of tools it used).
"""
import asyncio
import datetime as dt
import json
import os
import sys

import requests
from mcp import ClientSession, StdioServerParameters
from mcp.client.stdio import stdio_client

import config

HERE = os.path.dirname(os.path.abspath(__file__))
MAX_TOOL_ROUNDS = 5

SYSTEM_PROMPT = """You are a helpful assistant for a personal expense tracker. Today is {today}.
Amounts are in Indian Rupees (Rs.). Answer in simple, short English.
Use the tools to get real numbers: never guess or invent amounts.
For totals or months, prefer get_total, monthly_report or category_report.
Only add, update or delete expenses when the user clearly asks for it.

Expenses that look related to the question (found by search):
{context}"""


def _tool_text(result):
    parts = [c.text for c in result.content if getattr(c, "type", "") == "text"]
    text = "\n".join(parts) or "(no output)"
    return ("ERROR: " + text) if result.is_error else text


def _ollama_tools(mcp_tools):
    return [{"type": "function",
             "function": {"name": t.name, "description": t.description or "", "parameters": t.input_schema}}
            for t in mcp_tools]


def _ollama_chat(messages, tools):
    r = requests.post(f"{config.OLLAMA_URL}/api/chat",
                      json={"model": config.CHAT_MODEL, "messages": messages, "tools": tools, "stream": False},
                      timeout=300)
    if not r.ok:
        raise RuntimeError(f"Ollama chat failed ({r.status_code}): {r.text[:200]}. "
                           f"Is Ollama running, and is '{config.CHAT_MODEL}' pulled?")
    return r.json()["message"]


async def ask_async(question, history=None, token=None, allow_changes=False):
    """Answer one question. history = earlier [{"role": ..., "content": ...}] messages."""
    env = dict(os.environ)
    env["EXPENSE_ALLOW_CHANGES"] = "true" if allow_changes else "false"
    if token:
        env["EXPENSE_API_TOKEN"] = token
    params = StdioServerParameters(command=sys.executable, args=[os.path.join(HERE, "mcp_server.py")],
                                   env=env, cwd=HERE)
    used_tools = []

    async with stdio_client(params) as (read, write):
        async with ClientSession(read, write) as session:
            await session.initialize()
            tools = (await session.list_tools()).tools

            # RAG: find related expenses first
            try:
                context = _tool_text(await session.call_tool("search_expenses", {"query": question}))
            except Exception as e:  # RAG is a bonus: carry on without it
                context = f"(search unavailable: {e})"

            messages = [{"role": "system",
                         "content": SYSTEM_PROMPT.format(today=dt.date.today().isoformat(), context=context)}]
            messages += history or []
            messages.append({"role": "user", "content": question})

            for _ in range(MAX_TOOL_ROUNDS):
                reply = await asyncio.to_thread(_ollama_chat, messages, _ollama_tools(tools))
                messages.append(reply)
                calls = reply.get("tool_calls") or []
                if not calls:
                    return {"answer": reply.get("content", "").strip(), "tools_used": used_tools, "context": context}
                for call in calls:
                    name = call["function"]["name"]
                    args = call["function"].get("arguments") or {}
                    if isinstance(args, str):
                        args = json.loads(args or "{}")
                    try:
                        output = _tool_text(await session.call_tool(name, args))
                    except Exception as e:
                        output = f"ERROR: {e}"
                    used_tools.append({"tool": name, "arguments": args, "result": output})
                    messages.append({"role": "tool", "tool_name": name, "content": output})

            return {"answer": "Sorry, I could not finish that. Please ask in a simpler way.",
                    "tools_used": used_tools, "context": context}


def ask(question, history=None, token=None, allow_changes=False):
    """Same as ask_async, for normal (non-async) code like Streamlit."""
    return asyncio.run(ask_async(question, history, token, allow_changes))
