# Contributing to Voyagix

Thank you for your interest in contributing to Voyagix!

## Development Workflow

1. Fork or branch from `main` (e.g. `feat/your-feature` or `fix/your-bug`).
2. Copy `.env.example` to `.env` and configure your local MySQL credentials and `APP_CRYPTO_KEY`.
3. Never commit `.env`, API keys, database passwords, or private data.
4. Ensure all tests pass before opening a pull request:
   ```bash
   mvn -B test
   ```
5. Follow existing Java/Spring JDBC and vanilla JS conventions, keeping SQL queries parameterized and HTML outputs escaped via `UI.escapeHtml`.
