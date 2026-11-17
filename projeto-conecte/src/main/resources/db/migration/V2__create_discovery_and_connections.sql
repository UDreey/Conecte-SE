CREATE TABLE connections (
    id UUID PRIMARY KEY,
    requester_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    receiver_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status VARCHAR(12) NOT NULL CHECK (status IN ('PENDENTE', 'ACEITA', 'RECUSADA', 'CANCELADA')),
    message VARCHAR(250),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    responded_at TIMESTAMPTZ,
    CONSTRAINT chk_connections_different_users CHECK (requester_id <> receiver_id)
);
CREATE UNIQUE INDEX uq_connections_user_pair
    ON connections (LEAST(requester_id, receiver_id), GREATEST(requester_id, receiver_id));
CREATE INDEX idx_connections_requester_status ON connections(requester_id, status);
CREATE INDEX idx_connections_receiver_status ON connections(receiver_id, status);

CREATE TABLE favorites (
    id UUID PRIMARY KEY,
    owner_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    target_user_id UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_favorites_owner_target UNIQUE (owner_user_id, target_user_id),
    CONSTRAINT chk_favorites_different_users CHECK (owner_user_id <> target_user_id)
);
CREATE INDEX idx_favorites_target_user_id ON favorites(target_user_id);
