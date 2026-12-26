"""RAG part: finds the expenses that match a question by MEANING, not just exact words.

How it works:
1. Each expense becomes one sentence, e.g. "On 2026-12-05 spent Rs. 250.00 on Food: Lunch (ID 101)".
2. Ollama's embedding model (nomic-embed-text) turns each sentence into a vector (a list of numbers).
3. The question is turned into a vector too.
4. The expenses whose vectors are closest to the question's vector (cosine similarity) are returned.
Vectors are saved in rag_index.json, so each expense is embedded only once.
"""
import hashlib
import json
import math
import os

import requests

import config


def expense_to_text(e):
    return (f"On {e['date']} spent Rs. {e['amount']:.2f} on {e['category']}: "
            f"{e['description']} (ID {e['expenseId']})")


class ExpenseRAG:
    def __init__(self, index_file=config.RAG_INDEX_FILE):
        self.index_file = index_file
        self.cache = self._load()          # {text_hash: vector}

    # ---------- Ollama embeddings ----------
    def _embed(self, texts, prefix):
        # nomic-embed-text works best with these task prefixes
        r = requests.post(f"{config.OLLAMA_URL}/api/embed",
                          json={"model": config.EMBED_MODEL, "input": [prefix + t for t in texts]},
                          timeout=120)
        if not r.ok:
            raise RuntimeError(f"Ollama embedding failed ({r.status_code}): {r.text[:200]}. "
                               f"Is Ollama running, and is '{config.EMBED_MODEL}' pulled?")
        return r.json()["embeddings"]

    # ---------- cache ----------
    def _load(self):
        if os.path.exists(self.index_file):
            try:
                with open(self.index_file, encoding="utf-8") as f:
                    return json.load(f)
            except (OSError, ValueError):
                return {}
        return {}

    def _save(self):
        with open(self.index_file, "w", encoding="utf-8") as f:
            json.dump(self.cache, f)

    @staticmethod
    def _key(text):
        return hashlib.sha1(text.encode("utf-8")).hexdigest()

    # ---------- search ----------
    def search(self, question, expenses, top_k=config.RAG_TOP_K):
        """Return the top_k expenses most related to the question, with a score from 0 to 1."""
        if not expenses:
            return []
        texts = [expense_to_text(e) for e in expenses]
        missing = [t for t in texts if self._key(t) not in self.cache]
        if missing:
            for t, v in zip(missing, self._embed(missing, "search_document: ")):
                self.cache[self._key(t)] = v
            self._save()
        q = self._embed([question], "search_query: ")[0]
        scored = [(self._cosine(q, self.cache[self._key(t)]), e, t) for e, t in zip(expenses, texts)]
        scored.sort(key=lambda s: s[0], reverse=True)
        return [{"score": round(s, 3), "text": t, "expense": e} for s, e, t in scored[:top_k]]

    @staticmethod
    def _cosine(a, b):
        dot = sum(x * y for x, y in zip(a, b))
        na = math.sqrt(sum(x * x for x in a))
        nb = math.sqrt(sum(y * y for y in b))
        return dot / (na * nb) if na and nb else 0.0
