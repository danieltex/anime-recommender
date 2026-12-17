CREATE TABLE app_user (
    id            BIGSERIAL PRIMARY KEY,
    google_sub    TEXT        NOT NULL UNIQUE,
    email         TEXT        NOT NULL,
    display_name  TEXT        NOT NULL,
    avatar_url    TEXT,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE anime (
    id               BIGSERIAL PRIMARY KEY,
    source_key       TEXT        NOT NULL UNIQUE, -- MAL url when available, else first source url
    title            TEXT        NOT NULL,
    type             TEXT        NOT NULL,
    status           TEXT        NOT NULL,
    episodes         INT         NOT NULL DEFAULT 0,
    season           TEXT,
    season_year      INT,
    duration_seconds INT,
    score            NUMERIC(4, 2),
    picture          TEXT,
    thumbnail        TEXT,
    synonyms         JSONB       NOT NULL DEFAULT '[]',
    studios          JSONB       NOT NULL DEFAULT '[]',
    tags             JSONB       NOT NULL DEFAULT '[]',
    sources          JSONB       NOT NULL DEFAULT '[]'
);
CREATE INDEX anime_title_lower_idx ON anime (lower(title));

CREATE TABLE anime_relation (
    anime_id         BIGINT NOT NULL REFERENCES anime (id) ON DELETE CASCADE,
    related_anime_id BIGINT NOT NULL REFERENCES anime (id) ON DELETE CASCADE,
    PRIMARY KEY (anime_id, related_anime_id)
);

-- A user's relationship with an anime: what they did, and how they felt about it.
CREATE TABLE user_anime (
    user_id    BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    anime_id   BIGINT      NOT NULL REFERENCES anime (id) ON DELETE CASCADE,
    status     TEXT        NOT NULL CHECK (status IN ('WATCHED', 'STARTED', 'NOT_INTERESTED')),
    reaction   TEXT        CHECK (reaction IN ('LOVED', 'LIKED', 'DISLIKED')),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (user_id, anime_id),
    CHECK (reaction IS NULL OR status IN ('WATCHED', 'STARTED'))
);

CREATE TABLE anime_list (
    id          BIGSERIAL PRIMARY KEY,
    owner_id    BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    slug        TEXT        NOT NULL UNIQUE, -- public share url: /l/{slug}
    title       TEXT        NOT NULL,
    description TEXT,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE anime_list_item (
    list_id  BIGINT NOT NULL REFERENCES anime_list (id) ON DELETE CASCADE,
    anime_id BIGINT NOT NULL REFERENCES anime (id) ON DELETE CASCADE,
    PRIMARY KEY (list_id, anime_id)
);

-- Other users ranking the animes of a list (1 = best, unique per user/list).
CREATE TABLE list_ranking (
    list_id  BIGINT NOT NULL,
    anime_id BIGINT NOT NULL,
    user_id  BIGINT NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    position INT    NOT NULL CHECK (position > 0),
    PRIMARY KEY (list_id, anime_id, user_id),
    UNIQUE (list_id, user_id, position),
    FOREIGN KEY (list_id, anime_id) REFERENCES anime_list_item (list_id, anime_id) ON DELETE CASCADE
);

-- Suggestions of new animes for a list, pending owner approval.
CREATE TABLE list_suggestion (
    id         BIGSERIAL PRIMARY KEY,
    list_id    BIGINT      NOT NULL REFERENCES anime_list (id) ON DELETE CASCADE,
    anime_id   BIGINT      NOT NULL REFERENCES anime (id) ON DELETE CASCADE,
    user_id    BIGINT      NOT NULL REFERENCES app_user (id) ON DELETE CASCADE,
    status     TEXT        NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'ACCEPTED', 'REJECTED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    UNIQUE (list_id, anime_id, user_id)
);
