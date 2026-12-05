FROM python:3.12-slim
WORKDIR /app
COPY pyproject.toml ./
COPY src ./src
COPY corpus ./corpus
ENV ASSISTANT_CORPUS=/app/corpus
RUN pip install --no-cache-dir .
RUN useradd -r app
USER app
EXPOSE 8003
HEALTHCHECK --interval=10s CMD python -c "import urllib.request;urllib.request.urlopen('http://localhost:8003/docs')"
CMD ["uvicorn", "assistant.api:app", "--host", "0.0.0.0", "--port", "8003"]
