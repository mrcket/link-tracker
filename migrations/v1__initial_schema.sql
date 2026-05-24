CREATE TABLE chats
(
    chat_id BIGINT PRIMARY KEY
);

CREATE TABLE links
(
    id              BIGSERIAL PRIMARY KEY,
    url             TEXT NOT NULL UNIQUE,
    last_updated_at TIMESTAMPTZ
);

CREATE INDEX idx_links_url ON links (url);

CREATE TABLE subscriptions
(
    chat_id BIGINT NOT NULL REFERENCES chats (chat_id) ON DELETE CASCADE,
    link_id BIGINT NOT NULL REFERENCES links (id) ON DELETE CASCADE,
    PRIMARY KEY (chat_id, link_id)
);

CREATE INDEX idx_subscriptions_chat_id ON subscriptions (chat_id);
CREATE INDEX idx_subscriptions_link_id ON subscriptions (link_id);

CREATE TABLE subscription_tags
(
    chat_id BIGINT NOT NULL,
    link_id BIGINT NOT NULL,
    tag     TEXT NOT NULL,
    FOREIGN KEY (chat_id, link_id) REFERENCES subscriptions (chat_id, link_id) ON DELETE CASCADE,
    PRIMARY KEY (chat_id, link_id, tag)
);

CREATE TABLE subscription_filters
(
    chat_id BIGINT NOT NULL,
    link_id BIGINT NOT NULL,
    filter  TEXT NOT NULL,
    FOREIGN KEY (chat_id, link_id) REFERENCES subscriptions (chat_id, link_id) ON DELETE CASCADE,
    PRIMARY KEY (chat_id, link_id, filter)
);
