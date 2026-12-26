"""Chat with your expenses in the terminal.

Run:  python chat.py
Needs: Spring Boot API running, Ollama running, and login details:
  set EXPENSE_API_USERNAME=hema
  set EXPENSE_API_PASSWORD=secret123
"""
from assistant import ask

print("Expense assistant (type 'exit' to stop)")
history = []
while True:
    question = input("\nYou: ").strip()
    if question.lower() in ("exit", "quit"):
        break
    if not question:
        continue
    result = ask(question, history, allow_changes=True)
    for t in result["tools_used"]:
        print(f"  [tool] {t['tool']}({t['arguments']})")
    print("AI:", result["answer"])
    history += [{"role": "user", "content": question}, {"role": "assistant", "content": result["answer"]}]
    history = history[-10:]   # keep the last 5 turns
