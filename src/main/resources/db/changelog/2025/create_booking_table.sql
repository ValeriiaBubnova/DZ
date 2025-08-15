CREATE TABLE IF NOT EXISTS booking (
         id  BIGSERIAL PRIMARY KEY,
         status       VARCHAR(20)  NOT NULL,
         reserved_at  TIMESTAMP    NOT NULL,
         paid         BOOLEAN      NOT NULL DEFAULT FALSE)
