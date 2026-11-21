USE community_app;

ALTER TABLE users
    ADD COLUMN is_approved BOOLEAN NOT NULL DEFAULT TRUE;
