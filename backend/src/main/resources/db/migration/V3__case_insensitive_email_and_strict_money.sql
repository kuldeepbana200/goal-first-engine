-- Store comparisons case-insensitively even if users already have mixed-case email values.
CREATE UNIQUE INDEX uk_app_users_email_lower
    ON app_users (lower(email));

-- Monthly net income is required and must be strictly positive.
ALTER TABLE financial_profiles
    DROP CONSTRAINT IF EXISTS chk_financial_profiles_income_non_negative,
    ADD CONSTRAINT chk_financial_profiles_monthly_income_positive
        CHECK (monthly_net_income > 0);
