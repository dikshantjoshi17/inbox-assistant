# Margin • Smart Email Assistant

A single-user editor built with Java 17, Spring Boot, Spring AI, Ollama, Redis and PostgreSQL with pgvector. Paste an email to receive a category, a summary and a draft. It does not read your mailbox or send anything.

## Run locally

Install Docker Desktop with Compose and start it. First launch downloads two models and several container images, so allow several GB of free disk space and an internet connection.

On Windows double-click Start.cmd. On the first run it creates two random passwords in a local .env file. Read INBOX_PASSWORD in that file and keep it private. Alternatively create a file called .env in this directory with these two lines, replacing each example with a different long random value.

```
INBOX_PASSWORD=replace_with_your_own_login_password
DB_PASSWORD=replace_with_a_different_database_password
```

Run `docker compose up --build`. Wait for the models service to exit successfully and the app to start. Visit http://localhost:8081 and sign in as **owner** using INBOX_PASSWORD. Stop with `docker compose down`. Model and database volumes persist. Changing DB_PASSWORD after the first initialization requires updating the database password too.

## Try it with fictional data

1. Enter “The Atlas demo is planned for Thursday at 3 pm. Mira is presenting.” Click Remember note.
2. Enter “Hi, when is the Atlas demo and who will present it?” Click Analyse email.
3. Check the summary and proposed reply against your note. Retrieval depends on semantic similarity. Review output before using it.
4. Repeat the same request. Redis can reuse the draft for ten minutes. Click Clear notes and repeat to test the context change.

## Implementation

- Spring Security supplies form login and CSRF protection. GET /api/token returns a token and header name for authenticated browser requests.
- POST /api/process takes {"text":"...", "remember":false}. Use true to store a note instead of generating a reply. DELETE /api/notes removes the account's saved notes.
- The API passes the signed-in identity into an asynchronous worker. Common email and phone patterns are masked before inference. The embedding model is nomic-embed-text with 768 dimensions.
- PostgreSQL retrieves up to three account-scoped notes using cosine distance below 0.55. The draft model is qwen2.5:3b. A SHA-256 key incorporates the user, context and message. Only the generation step is cached. The request waits for the async result.
- No external LLM key is required. The system instruction separates the task from untrusted text. Masking is heuristic and can miss sensitive content. Use synthetic messages only. Notes are persisted in PostgreSQL and cached replies can remain for ten minutes after deletion.

## Verify and troubleshoot

Run `mvn clean verify` with Java 17 and Maven 3.9 to execute tests. Check `docker compose logs models app` if startup stalls. Inspect `docker compose exec ollama ollama list` to confirm both models are present. Redis statistics are available via `docker compose exec redis redis-cli INFO stats`.

To measure cache impact, warm the model, time 20 different fictional messages, then repeat each with identical context. Compare median durations and record the machine and models. No speedup percentage is established here.

