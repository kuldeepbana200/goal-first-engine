-- Core identity table. Use app_users instead of the reserved-looking name "user".
CREATE TABLE app_users (
                           id UUID PRIMARY KEY,
                           name VARCHAR(120) NOT NULL,
                           email VARCHAR(255) NOT NULL,
                           created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                           CONSTRAINT uk_app_users_email UNIQUE (email),
                           CONSTRAINT chk_app_users_name_not_blank CHECK (length(trim(name)) > 0),
                           CONSTRAINT chk_app_users_email_not_blank CHECK (length(trim(email)) > 0)
);

-- One current financial profile per user.
-- Nullable financial values represent unknown / not-yet-provided data, not zero.
CREATE TABLE financial_profiles (
                                    id UUID PRIMARY KEY,
                                    user_id UUID NOT NULL,
                                    monthly_net_income NUMERIC(14, 2) NOT NULL,
                                    income_stability VARCHAR(24) NOT NULL,
                                    essential_expenses NUMERIC(14, 2),
                                    emi_total NUMERIC(14, 2),
                                    other_commitments NUMERIC(14, 2),
                                    cash_buffer NUMERIC(14, 2),
                                    emergency_fund_amount NUMERIC(14, 2),
                                    risk_preference VARCHAR(24) NOT NULL,
                                    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    CONSTRAINT uk_financial_profiles_user_id UNIQUE (user_id),
                                    CONSTRAINT fk_financial_profiles_user
                                        FOREIGN KEY (user_id) REFERENCES app_users (id) ON DELETE CASCADE,
                                    CONSTRAINT chk_financial_profiles_income_non_negative CHECK (monthly_net_income >= 0),
                                    CONSTRAINT chk_financial_profiles_expenses_non_negative CHECK (essential_expenses IS NULL OR essential_expenses >= 0),
                                    CONSTRAINT chk_financial_profiles_emi_non_negative CHECK (emi_total IS NULL OR emi_total >= 0),
                                    CONSTRAINT chk_financial_profiles_commitments_non_negative CHECK (other_commitments IS NULL OR other_commitments >= 0),
                                    CONSTRAINT chk_financial_profiles_cash_buffer_non_negative CHECK (cash_buffer IS NULL OR cash_buffer >= 0),
                                    CONSTRAINT chk_financial_profiles_emergency_fund_non_negative CHECK (emergency_fund_amount IS NULL OR emergency_fund_amount >= 0)
);


-- A user can create multiple financial goals.
CREATE TABLE goals (
                       id UUID PRIMARY KEY,
                       user_id UUID NOT NULL,
                       title VARCHAR(150) NOT NULL,
                       goal_type VARCHAR(40) NOT NULL,
                       current_cost NUMERIC(14, 2) NOT NULL,
                       target_date DATE NOT NULL,
                       deadline_flexibility VARCHAR(20) NOT NULL,
                       priority VARCHAR(20) NOT NULL,
                       created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                       CONSTRAINT fk_goals_user
                           FOREIGN KEY (user_id) REFERENCES app_users (id) ON DELETE CASCADE,
                       CONSTRAINT chk_goals_title_not_blank CHECK (length(trim(title)) > 0),
                       CONSTRAINT chk_goals_current_cost_positive CHECK (current_cost > 0)
);

CREATE INDEX idx_goals_user_id ON goals (user_id);
CREATE INDEX idx_goals_target_date ON goals (target_date);

-- One funding record per goal. Explicit zero is allowed; unknown is not silently defaulted.
CREATE TABLE goal_funding (
                              id UUID PRIMARY KEY,
                              goal_id UUID NOT NULL,
                              existing_savings NUMERIC(14, 2) NOT NULL,
                              planned_monthly_contribution NUMERIC(14, 2) NOT NULL,
                              created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT uk_goal_funding_goal_id UNIQUE (goal_id),
                              CONSTRAINT fk_goal_funding_goal
                                  FOREIGN KEY (goal_id) REFERENCES goals (id) ON DELETE CASCADE,
                              CONSTRAINT chk_goal_funding_existing_savings_non_negative CHECK (existing_savings >= 0),
                              CONSTRAINT chk_goal_funding_monthly_contribution_non_negative CHECK (planned_monthly_contribution >= 0)
);

