# Provisional PLogIt upload contract

JR-072 specifies an unregistered Java adapter for isolated tests. No published API or new producer format.

- Server provides the session token, CSRF header, a persisted target scope, and the expected numeric PLogIt engagement for its issuer. The file cannot pick its own destination. Authorization requires active scope membership and the existing import role policy.
- Use POST with raw octet-stream, a single basename with one `.json` extension and 1–115 ASCII letters, digits, underscores, spaces or hyphens before it. Start with a letter or digit. The basename is validated, discarded and never used for storage. Filename validation does not substitute for JSON parsing.
- The request gate caps reads at 2,097,152 bytes plus one sentinel. The parser accepts at most 2,000,000 bytes and depth 32. The declared size cannot exceed the parser limit. Unknown lengths are bounded by the gate and parser. Byte counts, UTF-8 and JSON shape are checked before DB work.
- Report new, reused and omitted counts separately, with batch ID, original source identifiers and filename-only media flags. The omitted count is the difference between the producer total and selected logs. No imported media is opened, fetched, or marked verified.
- Synthetic success uses `plogit-multilog.json`, with producer ID 42, new 2, omitted 2 and media absent. Rejection cases include a path-like or active filename, excessive bytes or JSON depth, mismatched producer engagement, or invalid session/CSRF. Responses must omit raw input, tokens, filenames and database details.

DEC-2026-04/06 and INT-001 are open. Release still requires real PLogIt exports, approved server binding, upload and privacy policy, ingress limits and security acceptance. See the [OWASP File Upload Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/File_Upload_Cheat_Sheet.html) for filename, authorization, size and CSRF controls (reviewed 2026-11-22).
