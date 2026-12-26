"""All settings in one place. Each one can be changed with an environment variable."""
import os

# Spring Boot API
API_URL = os.getenv("EXPENSE_API_URL", "http://localhost:8080").rstrip("/")
API_TOKEN = os.getenv("EXPENSE_API_TOKEN")          # a JWT token (used by the Streamlit chat)
API_USERNAME = os.getenv("EXPENSE_API_USERNAME")    # or log in with username + password
API_PASSWORD = os.getenv("EXPENSE_API_PASSWORD")

# Ollama (runs on your laptop)
OLLAMA_URL = os.getenv("OLLAMA_URL", "http://localhost:11434").rstrip("/")
CHAT_MODEL = os.getenv("OLLAMA_CHAT_MODEL", "llama3.2:3b")         # answers questions, calls tools
EMBED_MODEL = os.getenv("OLLAMA_EMBED_MODEL", "nomic-embed-text")  # turns text into vectors for RAG

# RAG
RAG_INDEX_FILE = os.getenv("RAG_INDEX_FILE", os.path.join(os.path.dirname(__file__), "rag_index.json"))
RAG_TOP_K = int(os.getenv("RAG_TOP_K", "5"))
