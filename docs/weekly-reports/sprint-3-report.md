# Weekly Report: Week [n]  (Sprint 3)

**Main role this week:** Backend (and Test-Docs)

## Completed
- Help-request matching (US-07): a HELP post is matched to senior students with fixed keywords that point to tags (`GET /api/help-requests/{postId}/matches`). No LLM is used, the text is only compared with a keyword list. Only the author or an admin can ask for matches.
- Outdated posts (US-08): an active post that was not edited or renewed for 30 days (`app.posts.outdated-days`) is shown to its author, who can renew or close it. The menu shows a counter and there is an Outdated page.
- Moderation (US-09): users report posts, an admin sees the reports and removes a post (status REMOVED, the row is kept) or dismisses a report. New table `post_report` with a migration file, new Admin page.
- Messages: unread counter, mark as read, reply in the inbox. My posts page shows posts of every status. An admin can mark senior students. Edit and delete of the own post in the Vue page.
- 78 new unit tests (86 in total) and `scripts/smoke-test.sh`, a script with 42 curl checks that ran against the real database with 0 failures.
- Test plan: T-08 to T-18, S-04, S-05 and S-07 to S-09 have results; the failures and fixes are recorded in the notes of `03-test-plan.md`.

## In progress
- T-19: clicking through the new Vue pages in the browser (inbox reply, My posts, edit and delete, Admin page). They compile, but I have not tested them by hand yet.
- Sprint review minutes (`docs/meetings/sprint-3-review.md`).

## Problems and how I solved them
- After applying a patch the new endpoints answered with Spring's own 404 page. The error body had the Spring format and not our `{"error": ...}` format, so the request never reached our code: the old version of the app was still running (once the test run configuration was selected instead of `IntlhubApplication`). I stopped the app, checked that port 8080 was free with `lsof -i :8080`, and started `IntlhubApplication` again.
- A unit test found a real bug in `ModerationService`: the status text was made upper case with the language of the computer, so on a Turkish system "dismissed" became "DISMISSED" with a dotted capital I and was rejected. I changed it to `toUpperCase(Locale.ROOT)`.
- Some curl calls returned 401 because the token had expired (24 hours) or because variables from another terminal tab were empty. I now log in at the start of `smoke-test.sh`, so all checks run in one go.
- `git pull` failed with an SSL error, my local `develop` was behind, and a patch did not apply. I checked the connection and compared with `git log` before applying anything else.

## Plan for next week
- Finish T-19 and fix what I find in the browser.
- Sprint 4 goals from the team standards: more AI security tests, demo video, preparation for the defense, individual summary.
- Clean the fake test users and test posts from the local database before the demo.

## PRs merged this week
- #[n] feature/help-matching
- #[n] feature/moderation-final (outdated posts, moderation, messages, My posts, senior flag, tests)

## AI usage this week (also logged in 04-ai-usage-log.md)
- Claude: design and code for the features above, unit tests, the curl script, documentation drafts, and help with git steps.
- My decisions: no LLM in the matching, REMOVED instead of deleting, the ADMIN role is set only in the database, the token stays in memory.
- How I checked it: 86 unit tests in IntelliJ, 42 curl checks against MySQL, review of the pull requests.
