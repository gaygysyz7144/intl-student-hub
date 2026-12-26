# Meeting minutes: Sprint review  Date: 2026-12-26

**Sprint:** 3   **Week:** [n]

## Done since last time
- Help-request matching (keywords to tags to senior students), outdated-post detection with renew and close, moderation with reports, messages (read, reply, unread counter), My posts, admin can mark seniors, edit and delete in the UI.
- 78 new unit tests (86 in total). `scripts/smoke-test.sh` ran 42 curl checks against the real database: 0 failed.
- Demo to myself: I ran the smoke script against the running application; I did not click through the new Vue pages yet.

## Plan until next time
- T-19: click through the new pages in the browser and fix what is broken.
- Sprint 4 (team standards): more AI security tests, demo video, defense preparation, individual summary.
- Remove the fake test users and test posts from the local database before the demo.

## Blockers / risks
- The new Vue pages were built but not tested by hand.
- The token is kept in memory only: refreshing the page logs the user out (known, accepted).
- An author learns about a removed post only on the My posts page, there is no notification.
- If `git pull` fails (SSL error) the local `develop` falls behind: check `git log` before applying patches.

## Decisions
- Matching and outdated detection are rule based, no LLM.
- A post that an admin removes gets the status REMOVED and stays in the database as evidence.
- The ADMIN role is set only in the database; the senior flag can be set by an admin through the API.
- A post is outdated after 30 days (setting in `application.yaml`); nothing is closed automatically.

## Sprint review only: goals met / not met, carried over
- Sprint goal (team standards): messages, intelligent module, integration.
- Met: messages with read marks and replies; intelligent module (tag recommendations, help-request matching, outdated detection); integration checked with 86 unit tests and 42 curl checks.
- Not met: browser test of the new pages (T-19).
- Carried over: T-19, AI security tests, demo video, defense preparation, individual summary.
