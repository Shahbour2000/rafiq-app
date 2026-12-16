-- Rafiq backend reference schema. DOCUMENT ONLY (Phase 0): not applied to any database, no Supabase project exists.
-- Plain Postgres so it also runs on a future home server.

create table installs (
  id uuid primary key,                       -- anonymous identity, no email, no phone
  created_at timestamptz not null default now(),
  last_seen_at timestamptz not null default now()
);

create table consents (
  install_id uuid not null references installs(id) on delete cascade,
  kind text not null check (kind in ('ai_analysis','mood_in_digest')),
  granted boolean not null,
  changed_at timestamptz not null default now(),
  primary key (install_id, kind)
);

create table analysis_audit (               -- metadata only, never the digest body; purged after 90 days
  id uuid primary key,
  install_id uuid not null references installs(id) on delete cascade,
  digest_id uuid not null,
  kind text not null check (kind in ('onboarding','daily','weekly')),
  request_bytes integer not null,
  provider text,
  model text,
  outcome text not null check (outcome in ('ok','rate_limited','too_large','invalid','unavailable','disabled')),
  created_at timestamptz not null default now()
);

create table inferences (
  id uuid primary key,
  install_id uuid not null references installs(id) on delete cascade,
  digest_id uuid not null,
  kind text not null,
  value text not null check (length(value) <= 80),
  day_kind text,
  confidence_provider numeric(3,2) not null check (confidence_provider between 0 and 1),
  evidence jsonb not null,
  provider text not null,
  model text not null,
  status text not null check (status in ('active','superseded','rejected','confirmed','expired')),
  created_at timestamptz not null default now()
);

create table recommendations (
  id uuid primary key,
  install_id uuid not null references installs(id) on delete cascade,
  digest_id uuid,
  source text not null check (source in ('on_device_rules','ai_provider')),
  target_rule_id text not null,
  change jsonb not null,
  reason_code text not null,
  status text not null check (status in ('proposed','accepted','rejected','expired')),
  created_at timestamptz not null default now()
);

create table ai_config (
  key text primary key,
  value jsonb not null                       -- e.g. max_request_bytes.* generated from shared/contracts/limits.json
);

-- Row-level security: an identity sees only its own rows.
alter table installs enable row level security;
alter table consents enable row level security;
alter table analysis_audit enable row level security;
alter table inferences enable row level security;
alter table recommendations enable row level security;
create policy own_installs on installs using (id = auth.uid());
create policy own_consents on consents using (install_id = auth.uid());
create policy own_audit on analysis_audit using (install_id = auth.uid());
create policy own_inferences on inferences using (install_id = auth.uid());
create policy own_recommendations on recommendations using (install_id = auth.uid());
-- Retention (90 days) is a scheduled job on the server side, defined in Phase 6.
