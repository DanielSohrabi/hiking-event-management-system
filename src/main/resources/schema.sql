-- CAR-HMS schema (PostgreSQL)

CREATE TABLE IF NOT EXISTS users (
    id            uuid         NOT NULL PRIMARY KEY,
    email         varchar(255) NOT NULL UNIQUE,
    password_hash varchar(120) NOT NULL,
    role          varchar(20)  NOT NULL,
    enabled       boolean      NOT NULL
);

CREATE TABLE IF NOT EXISTS invitations (
    id              uuid        NOT NULL PRIMARY KEY,
    invitation_code varchar(64) NOT NULL UNIQUE,
    is_active       boolean     NOT NULL DEFAULT TRUE
);

CREATE TABLE IF NOT EXISTS hikers (
    id                      uuid         NOT NULL PRIMARY KEY,
    user_account_id         uuid         NOT NULL UNIQUE REFERENCES users (id),
    first_name              varchar(100) NOT NULL,
    last_name               varchar(100) NOT NULL,
    email                   varchar(255) NOT NULL,
    phone_number            varchar(50)  NOT NULL,
    date_of_birth           date         NOT NULL,
    skill_level             varchar(20)  NOT NULL,
    membership_status       varchar(20)  NOT NULL,
    street                  varchar(255) NOT NULL,
    city                    varchar(100) NOT NULL,
    province                varchar(50)  NOT NULL,
    postal_code             varchar(20)  NOT NULL,
    emergency_contact_name  varchar(200) NOT NULL,
    emergency_contact_phone varchar(50)  NOT NULL,
    waiver_accepted_on      date,
    waiver_guardian_name    varchar(200),
    legal_guardian_name     varchar(200),
    organizer_level         varchar(20),
    cert_id                 uuid,
    cert_number             varchar(100),
    cert_issue_date         date,
    cert_expiry_date        date,
    cert_organizer_level    varchar(20)
);

CREATE TABLE IF NOT EXISTS trails (
    id               uuid             NOT NULL PRIMARY KEY,
    name             varchar(255)     NOT NULL,
    type             varchar(100)     NOT NULL,
    surface          varchar(100)     NOT NULL,
    difficulty       varchar(20)      NOT NULL,
    parking_avail    boolean          NOT NULL,
    hiking_permitted boolean          NOT NULL,
    open_season      varchar(20)      NOT NULL,
    open_start_month varchar(20)      NOT NULL,
    open_end_month   varchar(20)      NOT NULL,
    sector           varchar(100)     NOT NULL,
    area             varchar(100)     NOT NULL,
    start_latitude   double precision NOT NULL,
    start_longitude  double precision NOT NULL,
    path             text             NOT NULL
);

CREATE TABLE IF NOT EXISTS hikes (
    id                    uuid             NOT NULL PRIMARY KEY,
    creator_id            uuid             NOT NULL REFERENCES users (id),
    trail_id              uuid             NOT NULL REFERENCES trails (id),
    title                 varchar(255)     NOT NULL,
    description           text             NOT NULL,
    capacity              integer          NOT NULL,
    difficulty            varchar(30)      NOT NULL,
    start_date            timestamp        NOT NULL,
    duration_seconds      bigint           NOT NULL,
    registration_deadline timestamp        NOT NULL,
    meeting_latitude      double precision NOT NULL,
    meeting_longitude     double precision NOT NULL,
    status                varchar(20)      NOT NULL,
    cancelled_by          uuid REFERENCES users (id),
    cancellation_reason   text,
    cancelled_at          timestamp
);

CREATE TABLE IF NOT EXISTS hike_signups (
    id        uuid        NOT NULL PRIMARY KEY,
    hike_id   uuid        NOT NULL REFERENCES hikes (id) ON DELETE CASCADE,
    hiker_id  uuid        NOT NULL REFERENCES hikers (id),
    joined_at timestamp   NOT NULL,
    status    varchar(20) NOT NULL
);

-- No foreign keys on notifications / forecasts: they are an append-only log.
CREATE TABLE IF NOT EXISTS notifications (
    id                       uuid         NOT NULL PRIMARY KEY,
    hiker_id                 uuid         NOT NULL,
    hike_id                  uuid         NOT NULL,
    sent_date                timestamp    NOT NULL,
    email_address            varchar(255) NOT NULL,
    subject                  varchar(255) NOT NULL,
    body                     text         NOT NULL,
    includes_weather_warning boolean      NOT NULL,
    type                     varchar(50)  NOT NULL
);

CREATE TABLE IF NOT EXISTS weather_forecasts (
    id                     uuid             NOT NULL PRIMARY KEY,
    trail_id               uuid             NOT NULL,
    forecast_date          date             NOT NULL,
    retrieved_date         date             NOT NULL,
    condition_type         varchar(100)     NOT NULL,
    precipitation_predicted boolean         NOT NULL,
    temperature_value      double precision NOT NULL,
    temperature_unit       varchar(10)      NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_hikes_start_date ON hikes (start_date);
CREATE INDEX IF NOT EXISTS idx_signups_hike ON hike_signups (hike_id);

CREATE TABLE IF NOT EXISTS email_outbox (
    id uuid NOT NULL PRIMARY KEY,
    recipient varchar(255) NOT NULL,
    content text NOT NULL
);

CREATE TABLE IF NOT EXISTS revoked_tokens (
    token_fingerprint varchar(64) NOT NULL PRIMARY KEY,
    expires_at timestamp NOT NULL
);
