# Entity relationship diagram

```mermaid
erDiagram
  users ||--o{ print_requests : requests
  users ||--o{ auth_tokens : authenticates
  users {
    INT user_id PK
    VARCHAR full_name
    VARCHAR username UK
    VARCHAR password_hash
    ENUM role
    TIMESTAMP created_at
  }
  print_requests {
    INT request_id PK
    INT requester_id FK
    VARCHAR document_title
    INT page_count
    INT copies
    ENUM print_mode
    VARCHAR file_path
    ENUM status
    TIMESTAMP created_at
    TIMESTAMP deleted_at
  }
  auth_tokens {
    BIGINT token_id PK
    INT user_id FK
    CHAR token_hash UK
    TIMESTAMP created_at
    DATETIME expires_at
  }
```

Each requester can create many print requests. A user can hold multiple independent login tokens. Cancellation is represented by `deleted_at`; the row and PDF remain retained.
