# Security Policy

## Reporting a Vulnerability

If you discover a security vulnerability in Voyagix, please report it privately to the repository maintainer rather than opening a public issue.

## Security Practices

- **Secrets**: All database credentials, encryption keys (`APP_CRYPTO_KEY`), and API keys (`GEMINI_API_KEY`) must be supplied via environment variables. Never commit `.env` files.
- **Passwords**: Stored exclusively using BCrypt hashing via Spring Security's `PasswordEncoder`.
- **PII Encryption**: Phone numbers and street addresses are encrypted at rest using AES-256-GCM with a random 12-byte IV per record.
- **XML Processing**: External entities and DTDs are disabled (`SUPPORT_DTD=false`) to prevent XXE attacks.
- **CSRF & Headers**: Cookie-based CSRF protection (`XSRF-TOKEN` / `X-XSRF-TOKEN`), `HttpOnly` + `SameSite=Lax` session cookies, and standard security headers are enabled.
