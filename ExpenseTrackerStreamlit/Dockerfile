FROM python:3.12-slim
WORKDIR /app

# Install the Python libraries for both the website and the AI
COPY ExpenseTrackerStreamlit/requirements.txt web-requirements.txt
COPY ExpenseTrackerAI/requirements.txt ai-requirements.txt
RUN pip install --no-cache-dir -r web-requirements.txt -r ai-requirements.txt

# Copy the code of both apps
COPY ExpenseTrackerStreamlit ./ExpenseTrackerStreamlit
COPY ExpenseTrackerAI ./ExpenseTrackerAI
WORKDIR /app/ExpenseTrackerStreamlit

# Addresses used inside Docker
ENV API_BASE_URL=http://api:8080 \
    EXPENSE_API_URL=http://api:8080 \
    OLLAMA_URL=http://host.docker.internal:11434 \
    EXPENSE_AI_DIR=/app/ExpenseTrackerAI

EXPOSE 8501
CMD ["streamlit", "run", "app.py", "--server.address=0.0.0.0", "--server.port=8501", "--server.headless=true"]