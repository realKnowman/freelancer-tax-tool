-- Enable UUID generators if you want DB-side UUIDs (optional)
-- CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
-- CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Users (matches @Table(name="app_user"))
CREATE TABLE IF NOT EXISTS app_user (
  id UUID PRIMARY KEY,
  email TEXT UNIQUE NOT NULL,
  password_hash TEXT NOT NULL,
  full_name TEXT,
  role TEXT NOT NULL DEFAULT 'USER',
  created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

-- Accounts
CREATE TABLE IF NOT EXISTS account (
  id UUID PRIMARY KEY,
  user_id UUID NOT NULL REFERENCES app_user(id) ON DELETE CASCADE,
  business_name TEXT,
  country varchar(2) DEFAULT 'FI',
  currency varchar(3) DEFAULT 'EUR'
);

-- Categories
CREATE TABLE IF NOT EXISTS category (
  id UUID PRIMARY KEY,
  account_id UUID NOT NULL REFERENCES account(id) ON DELETE CASCADE,
  type TEXT NOT NULL CHECK (type IN ('INCOME','EXPENSE')),
  name TEXT NOT NULL,
  vat_rate NUMERIC(5,2) DEFAULT 24.00,
  is_active BOOLEAN DEFAULT TRUE,
  UNIQUE (account_id, type, name)
);

-- Transactions
CREATE TABLE IF NOT EXISTS transaction (
  id UUID PRIMARY KEY,
  account_id UUID NOT NULL REFERENCES account(id) ON DELETE CASCADE,
  type TEXT NOT NULL CHECK (type IN ('INCOME','EXPENSE')),
  tx_date DATE NOT NULL,
  amount_gross NUMERIC(12,2) NOT NULL,
  vat_rate NUMERIC(5,2) NOT NULL DEFAULT 24.00,
  amount_vat NUMERIC(12,2) NOT NULL,
  amount_net NUMERIC(12,2) NOT NULL,
  category_id UUID REFERENCES category(id),
  note TEXT,
  attachment_url TEXT
);

CREATE INDEX IF NOT EXISTS idx_tx_account_date ON transaction(account_id, tx_date);

-- RLS helpers & policies
DO $$ BEGIN PERFORM set_config('app.current_user_id','',true); EXCEPTION WHEN others THEN NULL; END $$;
CREATE SCHEMA IF NOT EXISTS app;

CREATE OR REPLACE FUNCTION app.current_user_uuid() RETURNS uuid
LANGUAGE sql STABLE AS $$
  SELECT NULLIF(current_setting('app.current_user_id', true),'')::uuid;
$$;

ALTER TABLE account ENABLE ROW LEVEL SECURITY;
ALTER TABLE category ENABLE ROW LEVEL SECURITY;
ALTER TABLE transaction ENABLE ROW LEVEL SECURITY;

DO $$
BEGIN
  IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname='account_isolation' AND tablename='account') THEN
    CREATE POLICY account_isolation ON account
      USING (user_id = app.current_user_uuid());
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname='category_isolation' AND tablename='category') THEN
    CREATE POLICY category_isolation ON category
      USING (account_id IN (SELECT id FROM account WHERE user_id = app.current_user_uuid()));
  END IF;
  IF NOT EXISTS (SELECT 1 FROM pg_policies WHERE policyname='transaction_isolation' AND tablename='transaction') THEN
    CREATE POLICY transaction_isolation ON transaction
      USING (account_id IN (SELECT id FROM account WHERE user_id = app.current_user_uuid()));
  END IF;
END $$;
