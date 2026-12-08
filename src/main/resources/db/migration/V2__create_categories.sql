CREATE TABLE categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(45) NOT NULL,
    type VARCHAR(45) NOT NULL,
    color VARCHAR(45),
    user_id BIGINT NOT NULL REFERENCES users(id)
);