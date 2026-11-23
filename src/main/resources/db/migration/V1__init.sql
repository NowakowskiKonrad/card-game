CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    player_id BIGINT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL
);

CREATE TABLE players (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    public_id UUID NOT NULL UNIQUE,
    name VARCHAR(50) NOT NULL
);

ALTER TABLE users
    ADD CONSTRAINT fk_users_player FOREIGN KEY (player_id) REFERENCES players (id);

ALTER TABLE players
    ADD CONSTRAINT fk_players_user FOREIGN KEY (user_id) REFERENCES users (id);

CREATE TABLE cards (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(255) NOT NULL UNIQUE,
    mana_cost INTEGER NOT NULL,
    damage INTEGER NOT NULL,
    description VARCHAR(500)
);

CREATE TABLE card_instances (
    id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    card_id BIGINT REFERENCES cards (id),
    player_id BIGINT REFERENCES players (id),
    name VARCHAR(255) NOT NULL,
    base_damage INTEGER NOT NULL,
    base_mana INTEGER NOT NULL,
    damage_modifier INTEGER NOT NULL,
    mana_modifier INTEGER NOT NULL
);

CREATE TABLE game_matches (
    id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    player1_id BIGINT REFERENCES players (id),
    player2_id BIGINT REFERENCES players (id),
    status VARCHAR(50) NOT NULL,
    winner UUID,
    game_state_json JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE game_logs (
    id BIGSERIAL PRIMARY KEY,
    sequence_number BIGINT NOT NULL,
    game_match_id BIGINT REFERENCES game_matches (id),
    player_id BIGINT REFERENCES players (id),
    action JSONB NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);