-- Both roles reserve a name here. Reusing a deleted name always produces a new ID.
CREATE TABLE wiki_account (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username VARCHAR_IGNORECASE(30) NOT NULL UNIQUE
);

CREATE TABLE admin (
    username VARCHAR_IGNORECASE(30) PRIMARY KEY REFERENCES wiki_account(username) ON DELETE CASCADE,
    password_hash CHAR(60) NOT NULL
);

CREATE TABLE wiki_user (
    username VARCHAR_IGNORECASE(30) PRIMARY KEY REFERENCES wiki_account(username) ON DELETE CASCADE,
    password_hash CHAR(60) NOT NULL
);

-- Session checks and account lists need only the ID, username and role.
CREATE VIEW account_summary AS
SELECT a.id, a.username, (d.username IS NOT NULL) AS is_admin
FROM wiki_account a LEFT JOIN admin d ON a.username = d.username;

CREATE TABLE category (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR_IGNORECASE(50) NOT NULL UNIQUE
);

CREATE TABLE article (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    title VARCHAR(120) NOT NULL,
    content VARCHAR(10000) NOT NULL,
    category_id BIGINT NOT NULL REFERENCES category(id) ON DELETE RESTRICT,
    updated_at TIMESTAMP DEFAULT LOCALTIMESTAMP NOT NULL
);

-- The left join keeps empty categories visible. COUNT(a.id) excludes their null article.
CREATE VIEW category_summary AS
SELECT c.id, c.name, COUNT(a.id) AS article_count
FROM category c LEFT JOIN article a ON a.category_id = c.id
GROUP BY c.id, c.name;
