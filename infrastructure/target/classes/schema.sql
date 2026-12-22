CREATE TABLE IF NOT EXISTS customer (
    id VARCHAR(100) PRIMARY KEY,
    name VARCHAR(255) NOT NULL
);

INSERT INTO customer (id, name)
VALUES ('42', 'Ada Lovelace')
ON CONFLICT (id) DO NOTHING;
