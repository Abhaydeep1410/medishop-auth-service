CREATE TABLE IF NOT EXISTS users (
                                     id          BIGSERIAL PRIMARY KEY,
                                     name        VARCHAR(255),
    email       VARCHAR(255) UNIQUE,
    password_hash VARCHAR(255),
    phone       VARCHAR(255),
    created_at  TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS users_roles (
                                           user_id BIGINT NOT NULL REFERENCES users(id),
    roles   VARCHAR(50) NOT NULL
    );

CREATE TABLE IF NOT EXISTS session (
                                       id            BIGSERIAL PRIMARY KEY,
                                       refresh_token VARCHAR(255),
    last_used_time TIMESTAMP,
    user_id       BIGINT REFERENCES users(id)
    );