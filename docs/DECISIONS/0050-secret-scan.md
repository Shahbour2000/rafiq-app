# 0050 - Secret scan of the repository and the APK

Status: proposed, 2027-01-01. Applies to plan sections 15 and 25 (CI secret scans of the repository and APK); code in `tools/check_secrets.py` and `.github/workflows/ci.yml`.

## What is refused

- Text with the shape of a private key, an AWS, Google, GitHub or Groq key, a Supabase secret key or service role token, or an `sk-` API key.
- A key store or an `.env` file, except `ci/debug.keystore` (0018) and `.env.example`.

## Readings

- **Public by design, so allowed:** the Supabase publishable key and the anonymous token (plan 15, 21.4).
- **A mention is not a key.** A pattern's name or a key header in a document passes; the header counts only with key text after it.
- **What was found is never printed**, only the file, the line and the kind: CI logs of a public repository are public (0004).
- **No new dependency and no third-party action.** The patterns are this project's; they are not a general scanner and miss secrets with no fixed shape, such as a password.

## Where it runs

On the files git would commit, in the checks job; on every entry of the debug APK, before it is uploaded.

## Not covered

The history of the repository (`docs/EXECUTION_GUIDE.md` has the command), and GitHub's own secret scanning, which is a repository setting.
