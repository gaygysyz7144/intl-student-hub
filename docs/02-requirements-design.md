# Requirements and Design

## 1. User stories
| ID | As a... | I want to... | So that... | Priority |
|---|---|---|---|---|
| US-01 | new student | register and log in | I have my own account | Must |
| US-02 | student | publish a post in a category (housing, second-hand, event, help, language) | others can see my offer or request | Must |
| US-03 | student | search and filter posts by category, city and keyword | I find what I need quickly | Must |
| US-04 | student | bookmark posts | I can find useful guides later | Should |
| US-05 | student | send private messages | I can contact the poster | Should |
| US-06 | student | choose need tags (renting, learn Chinese, same city) | I get relevant recommendations | Should |
| US-07 | student | get a senior student suggested for my help request | I get experienced help | Could |
| US-08 | poster | be reminded when my post is outdated | old posts do not mislead people | Could |
| US-09 | admin | remove inappropriate posts | the platform stays safe | Should |

## 2. Feature list
Register/login (JWT), post CRUD, search and filter, favorites, messages, tag-based recommendation, help-request keyword matching, outdated-post detection, admin moderation.

## 3. Data model
See `database/schema.sql`. Tables: user, tag, user_tag, post, post_tag, favorite, message.
```mermaid
erDiagram
    user ||--o{ post : writes
    user ||--o{ favorite : bookmarks
    post ||--o{ favorite : "is bookmarked in"
    user ||--o{ message : sends
    user ||--o{ message : receives
    user ||--o{ user_tag : has
    tag  ||--o{ user_tag : "is used by"
    post ||--o{ post_tag : has
    tag  ||--o{ post_tag : "is used by"

    user {
        BIGINT id PK
        VARCHAR username UK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR nationality
        VARCHAR city
        VARCHAR role
        TINYINT is_senior
        DATETIME created_at
    }
    post {
        BIGINT id PK
        BIGINT user_id FK
        VARCHAR category
        VARCHAR title
        TEXT content
        DECIMAL price
        VARCHAR city
        VARCHAR status
        DATETIME created_at
        DATETIME updated_at
    }
    tag {
        BIGINT id PK
        VARCHAR name UK
    }
    user_tag {
        BIGINT user_id PK
        BIGINT tag_id PK
    }
    post_tag {
        BIGINT post_id PK
        BIGINT tag_id PK
    }
    favorite {
        BIGINT user_id PK
        BIGINT post_id PK
        DATETIME created_at
    }
    message {
        BIGINT id PK
        BIGINT sender_id FK
        BIGINT receiver_id FK
        VARCHAR content
        TINYINT is_read
        DATETIME created_at
    }
```All foreign keys use ON DELETE CASCADE: deleting a user also deletes their posts, favorites and messages. user_tag, post_tag and favorite are join tables for many-to-many relations.

## 4. Architecture
Vue front end -> REST API (Spring Boot: controller, service, mapper) -> MySQL.
```mermaid
flowchart LR
    Vue["Vue 3 + Axios (planned)"] -->|"HTTP + JSON"| Interceptor
    subgraph Backend["Spring Boot backend"]
        Interceptor["JwtInterceptor"] --> Controller["controller"]
        Controller --> Service["service"]
        Service --> Mapper["mapper (MyBatis)"]
        Service -.->|"ApiException"| Handler["GlobalExceptionHandler"]
    end
    Mapper --> DB[("MySQL intl_hub")]
```

The interceptor checks the JWT and puts userId and role on the request. Controllers only pass data on, business rules (ownership, validation) live in services, and SQL lives only in mappers with `#{}` placeholders.

## 5. API description
| Method | URL | Purpose | Auth | Status |
|---|---|---|---|---|
| POST | /api/auth/register | Register | No | Implemented |
| POST | /api/auth/login | Log in, returns JWT | No | Implemented |
| GET | /api/users/me | Current user | Yes | Implemented |
| GET | /api/posts | List and search posts (category, city, keyword, page, size) | No | Implemented |
| POST | /api/posts | Create a post | Yes | Implemented |
| GET | /api/posts/{id} | Post details | No | Implemented |
| PUT | /api/posts/{id} | Update own post (owner or admin) | Yes | Implemented |
| DELETE | /api/posts/{id} | Delete own post (owner or admin) | Yes | Implemented |
| POST | /api/favorites/{postId} | Bookmark | Yes | Implemented |
| GET | /api/messages | My inbox: messages sent to me (page, size) | Yes | Implemented |
| POST | /api/messages | Send a message (body: receiverId, content up to 1000 characters) | Yes | Implemented |
| GET | /api/recommendations | Active posts of other users that share at least one tag with my interest tags (page, size) | Yes | Implemented |
| DELETE | /api/favorites/{postId} | Remove a bookmark | Yes | Implemented |
| GET | /api/favorites | My bookmarked posts (page, size) | Yes | Implemented |
| GET | /api/tags | List all tags | Yes | Implemented |
| GET | /api/users/me/tags | My interest tags | Yes | Implemented |
| PUT | /api/users/me/tags | Replace my interest tags (body: tagIds, at most 10) | Yes | Implemented |
| GET | /api/posts/{id}/tags | Tags of a post | No | Implemented |
| PUT | /api/posts/{id}/tags | Replace the tags of my post (owner or admin; body: tagIds, at most 10) | Yes | Implemented |
| GET | /api/help-requests/{postId}/matches | Senior students that fit my HELP post (owner or admin; at most 5) | Yes | Implemented |
| GET | /api/users/me/outdated-posts | My ACTIVE posts not edited or renewed for more than 30 days (page, size) | Yes | Implemented |
| POST | /api/posts/{id}/renew | Say that my post is still valid (owner or admin) | Yes | Implemented |
| POST | /api/posts/{id}/close | Close my post, it leaves the public list (owner or admin; repeating it is fine) | Yes | Implemented |
| POST | /api/posts/{id}/report | Report someone else's post with a reason (3 to 255 characters; once per user and post) | Yes | Implemented |
| GET | /api/admin/reports | Reports by status (OPEN by default, oldest first; page, size) | Yes, admin | Implemented |
| POST | /api/admin/posts/{id}/remove | Remove a post (status REMOVED) and close its open reports | Yes, admin | Implemented |
| POST | /api/admin/reports/{id}/dismiss | Dismiss an open report, the post stays | Yes, admin | Implemented |
| GET | /api/messages/unread-count | Number of my unread messages | Yes | Implemented |
| POST | /api/messages/{id}/read | Mark a message sent to me as read (someone else's message gives 404) | Yes | Implemented |
| GET | /api/users/me/posts | My own posts with every status (page, size) | Yes | Implemented |
| PUT | /api/admin/users/{id}/senior | Mark a user as senior student or remove the mark (body: isSenior) | Yes, admin | Implemented |

Errors are returned as `{"error": "..."}`. Validation errors also include a `fields` object, for example `{"fields": {"title": "..."}, "error": "Validation failed"}`. Verified status codes: register 201 (duplicate 409, invalid input 400), create post 201 (invalid input 400, no token 401), update/delete someone else's post 403, missing or deleted post 404, delete 204.Update 2026-10-28: read-only post endpoints (GET /api/posts and GET /api/posts/{id}) are also public so that visitors can browse without an account; all other /api/** URLs need a valid token.Messages: sending to yourself 400, unknown receiver 404, empty content 400.Tags: unknown tag id 400, tagging someone else's post 403, missing post 404.

## 6. Design decisions
**Authentication (decided 2026-10-15):** passwords are hashed with BCrypt (spring-security-crypto). Login returns a signed JWT (HS256, jjwt, 24 h). A HandlerInterceptor checks the token on every /api/** URL except /api/auth/**. Full Spring Security is not used, to keep the configuration small; it can be added later if complex roles are needed. The JWT secret lives in the git-ignored application-local.yaml.
**Favorites (decided 2026-10-29):** adding a post that is already a favorite and removing one that is not both succeed with 204 and change nothing (idempotent), so a double click in the UI cannot cause an error. A missing or inactive post returns 404.
**Messages (decided 2026-11-04):** the sender always comes from the token, never from the request. A user can only read messages addressed to them: the inbox query filters by receiver_id, and there is no endpoint that returns another user's messages. Marking a message as read is not implemented yet.
**Post tags (decided 2026-11-11):** tags are added to a post with a separate PUT /api/posts/{id}/tags instead of a tagIds field in the post request. This keeps the working create and update code and its tests unchanged. Only the owner or an admin can change the tags of a post, like for updating or deleting the post. Reading the tags is public, like reading the post.
**Recommendations (decided 2026-11-11):** rule-based, no LLM. A post is recommended when it shares at least one tag with the user's interest tags. Posts with more shared tags come first, then newer posts. The user's own posts and inactive posts are never shown. A user without interest tags gets an empty list.
**Help-request matching (decided 2026-11-30):** rule-based, no LLM. The title and text of a HELP post (first 2000 characters) are compared with a fixed keyword list (`HelpKeywordExtractor`) that maps words to the existing tags; the tags chosen for the post are added. Seniors (`is_senior = 1`) who have at least one of these tags in their interests are returned: most matching tags first, then same city as the post, then oldest account. The post author is never returned, and only public fields are shown (no email). Only the owner or an admin can request matches, so seniors cannot be listed through other people's posts. Text that contains no keyword (empty, meaningless or an instruction such as "ignore your rules") gives an empty list and a message, because the text is never interpreted, only compared with the list. Limits: English words and a few Chinese words only; a senior must have chosen interest tags; there is no endpoint yet to mark a user as senior (set `is_senior = 1` in the database for now).
Errors for matching: missing or inactive post 404, someone else's post 403, post that is not HELP 400, no token 401.
**Outdated posts (decided 2026-11-30):** rule-based, no LLM. A post is outdated when its status is ACTIVE and `updated_at` is more than `app.posts.outdated-days` days in the past (default 30, set in `application.yaml`). Editing a post counts as an update, because the column changes by itself. The date is compared in SQL with `NOW()`, so Java and MySQL cannot disagree about the time zone. Nothing is closed automatically: the owner gets a reminder (a menu entry with a counter and the page `/outdated`) and chooses *renew* (sets `updated_at` to now) or *close* (status CLOSED, so the post disappears from the public list and from recommendations, which only show ACTIVE posts). Renewing a closed post returns 409, closing a closed post succeeds and changes nothing. Limits: the same number of days is used for every category; a closed post cannot be re-opened yet, and its owner gets 404 when opening it by id.
Errors: someone else's post 403, missing post 404, renew of a closed post 409, no token 401.
**Messages, my posts, senior flag (decided 2026-12-02):** a message can be marked as read only by its receiver; for anyone else the answer is 404, so ids of private messages are not confirmed. The menu shows the number of unread messages. `GET /api/users/me/posts` returns the author's posts with every status, so a closed post or a post that an admin removed is visible to its author (this is the only notice an author gets about a removal). Admins can mark a user as senior student (`PUT /api/admin/users/{id}/senior`), which closes the gap of the help-request matching. Making a user admin stays possible only in the database, on purpose, so that a stolen token cannot create admins. The Vue pages got: edit and delete of the own post, reply and mark-as-read in the inbox, a My posts page. The token stays in memory only (decision of 2026-11-11, not changed).
**Moderation (decided 2026-12-02):** Users can report an active post of someone else with a short reason, once per user and post; reporting your own post is rejected. Only admins (role ADMIN in the token) see the reports and can *remove* a post or *dismiss* a report. Removing sets the post status to REMOVED and does not delete the row: the post disappears from the list, search, recommendations, favorites and reading by id (they only show ACTIVE posts), the evidence stays in the database, and all open reports about the post become ACTIONED. Dismissing sets DISMISSED. A report that was already handled cannot be changed (409). The owner's *close* never overwrites REMOVED. `DELETE /api/posts/{id}` (owner or admin) is unchanged and still deletes for good. Limits: nobody is notified (neither the author nor the reporter); a removed post cannot be restored yet; there is no endpoint to make a user admin or senior (set `role` or `is_senior` in the database; the role is stored in the token, so the user must log in again). Needs the new table `post_report` (`database/migrations/2026-12-02-post-report.sql`, run once on an existing database).
Errors for moderation: no token 401, not an admin 403, missing post or report 404, repeated report or handled report 409, own post 400.
