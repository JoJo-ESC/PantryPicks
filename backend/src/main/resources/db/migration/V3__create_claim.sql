create table claim (
    id                    bigint generated always as identity primary key,
    food_post_id          bigint        not null references food_post (id),
    pantry_id             bigint        not null references organization (id),
    driver_name           varchar(200)  not null,
    expected_arrival      timestamptz   not null,
    pickup_code           varchar(12)   not null,
    business_confirmed_at timestamptz,
    pantry_confirmed_at   timestamptz,
    status                varchar(20)   not null,
    rejection_reason      varchar(1000),
    created_at            timestamptz   not null,
    version               bigint        not null default 0,

    constraint claim_status_check
        check (status in ('ACTIVE', 'COMPLETED', 'CANCELLED', 'NO_SHOW', 'REJECTED')),
    -- A reason is required when the pantry turns food down, and only then.
    constraint claim_rejection_reason_check
        check ((status = 'REJECTED') = (rejection_reason is not null))
);

-- Backstop for the claim race: at most one active claim per post.
create unique index claim_one_active_per_post_idx on claim (food_post_id) where status = 'ACTIVE';

create index claim_pantry_id_idx on claim (pantry_id);
