ALTER TABLE app_users
    ADD COLUMN age INTEGER,
    ADD CONSTRAINT chk_app_users_age
        CHECK (age IS NULL OR (age BETWEEN 13 AND 120));
