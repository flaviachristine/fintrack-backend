CREATE TABLE transactions(
    id BIGSERIAL PRIMARY KEY,
    description VARCHAR(45) NOT NULL ,
    amount NUMERIC(12,2) NOT NULL ,
    type VARCHAR(45) NOT NULL ,
    date DATE NOT NULL ,
    created_at TIMESTAMP DEFAULT NOW() NOT NULL ,
    category_id BIGINT NOT NULL REFERENCES categories(id),
    user_id BIGINT NOT NULL REFERENCES users(id),

    CONSTRAINT amount
        CHECK ( amount >= 0 )
);