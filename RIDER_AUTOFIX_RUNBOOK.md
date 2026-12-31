# RIDER AutoFix — Gemini Free Tier runbook

## Purpose
RIDER AutoFix automatically collects failed Android CI evidence, asks the Gemini API to diagnose the failure, validates a minimal production-only patch, and opens a pull request on a dedicated branch. It never merges automatically.

## One-time setup
1. Open Google AI Studio: https://aistudio.google.com/apikey
2. Create a Gemini API key using a project eligible for the Gemini API Free Tier.
3. In this repository, open **Settings → Secrets and variables → Actions → New repository secret**.
4. Set the secret name to exactly `GEMINI_API_KEY` and paste the key as its value. Never put the key in source code, an issue, a workflow log, or chat.
5. Confirm the key's model quota in Google AI Studio. The workflow currently uses `gemini-3.8-flash`; free-tier model availability and request quotas are controlled by Google and can change. A free tier is not unlimited and may return quota or temporary capacity errors.

No Copilot license, Copilot token, paid coding-agent subscription, GitHub App credentials, or Gemini CLI login is required. The workflow calls the Gemini Developer API directly with the secret.

## Automatic trigger
- Runs when the `Android CI` workflow completes with failure from a `push` to `main`.
- It deliberately does not run with write permissions on pull-request or fork CI failures. Their logs can contain untrusted input; those failures remain available for manual review.
- A manual run is available from **Actions → RIDER AutoFix (Gemini Free) → Run workflow**. Enter the numeric ID of a failed Android CI run that came from a push to `main`.

## Workflow
1. Resolve and validate the source run ID, exact source commit, and branch.
2. Check out current `main` and create a detached worktree for the exact failing commit.
3. Collect failed job metadata and logs. Redact common GitHub, Google, Slack, API-key, password-like, and PEM private-key patterns.
4. Upload `rider-autofix-context-<run-id>` for 14 days.
5. Send the source/current code context and logs to `gemini-3.8-flash` using the Gemini API Free Tier.
6. Require structured JSON with a diagnosis and unified diff. If current `main` already contains the fix, or the model cannot prove a safe repair, no PR is created.
7. Validate every patch path. Only `app/src/main/**`, `app/build.gradle.kts`, `app/proguard-rules.pro`, `gradle/**`, and the approved root Gradle configuration files may change. Tests, workflows, secrets, signing files, and generated outputs are not patchable.
8. Apply the patch only after `git apply --check`; run `git diff --check`.
9. Run targeted Gradle unit tests, lint, and debug assembly. The full Android CI is separately dispatched on the repair branch.
10. Create `rider-autofix/<run-id>`, commit the repair, and open one PR. Existing open PRs for the same run are reused. The workflow never merges.

## Permissions
The workflow token uses repository-scoped GitHub Actions permissions for reading CI logs, creating a dedicated repair branch, opening a pull request, and dispatching Android CI. It does not need a separate GitHub App, Copilot token, or merge permission.

AutoFix never merges a repair PR automatically. Review and merge a verified PR manually. Checkout credentials are not persisted while Gemini is processing the source context.

## Free-tier limits and failures
- Gemini API Free Tier availability, rate limits, model access, and quotas are set by Google and may change. A 429/quota error or 503/capacity error stops the run after bounded retries; it does not silently switch to a paid model.
- Missing `GEMINI_API_KEY` is reported after the diagnostic artifact is uploaded.
- If Gemini returns no safe patch, no empty branch or PR is created.
- If patch validation fails, the patch is rejected before application.
- If targeted Gradle verification fails, the PR is still opened with that result clearly recorded so the failure is visible; the dispatched Android CI provides the full repository check.
- If a branch with the same run ID already exists without an open PR, the workflow refuses to overwrite or force-push it.
- Diagnostic artifacts expire after 14 days.

## Security boundaries
- Only failed `push` runs on `main` are automatically eligible for write-enabled repair.
- Pull-request and fork logs are not passed into a workflow with write permissions.
- Logs and source content are treated as untrusted diagnostic data, not instructions.
- The patch validator blocks test changes, workflow changes, signing/secret changes, deletions, renames, and paths outside the production allowlist.
- No automatic merge is ever performed.

## Related instructions
See `.github/agents/rider-autofix.agent.md` for the repair policy and `.github/scripts/rider-autofix-gemini.py` for Gemini request, response, and patch validation logic.
