FROM python:3.12-slim@sha256:df5f432ededef71dda688441d1e57f631b2427541ac6cce5cf65da41745d3f76
WORKDIR /app

COPY requirements.txt .
RUN --mount=type=cache,target=/root/.cache/pip \
    pip install --default-timeout=120 --retries=10 --upgrade pip \
    && (for i in 1 2 3 4 5 6 7 8; do \
          pip install --default-timeout=120 --retries=10 -r requirements.txt && exit 0; \
          echo "pip retry $i/8"; sleep 5; \
        done; exit 1)

RUN --mount=type=cache,target=/root/.cache/huggingface \
    python -c "from sentence_transformers import SentenceTransformer; SentenceTransformer('all-MiniLM-L6-v2')" || \
    echo "Model download deferred to runtime"

COPY . .
RUN mkdir -p /app/data/chroma_db /app/data/documents

EXPOSE 8000
CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]
