create table food_post (
    id                bigint generated always as identity primary key,
    business_id       bigint        not null references organization (id),
    title             varchar(200)  not null,
    category          varchar(30)   not null,
    quantity          varchar(200)  not null,
    pickup_start      timestamptz   not null,
    pickup_end        timestamptz   not null,
    storage           varchar(20)   not null,
    allergens_unknown boolean       not null,
    use_by            date,
    notes             varchar(2000),
    status            varchar(20)   not null,
    version           bigint        not null default 0,

    constraint food_post_category_check
        check (category in ('PRODUCE', 'BAKERY', 'DAIRY', 'MEAT', 'PREPARED', 'PANTRY_STAPLES', 'OTHER')),
    constraint food_post_storage_check
        check (storage in ('ROOM_TEMP', 'REFRIGERATED', 'FROZEN', 'HOT')),
    constraint food_post_status_check
        check (status in ('AVAILABLE', 'CLAIMED', 'COMPLETED', 'CANCELLED', 'EXPIRED', 'REJECTED')),
    constraint food_post_pickup_window_check
        check (pickup_end > pickup_start)
);

create index food_post_business_id_idx on food_post (business_id);
-- Browsing and the expiry job both look for available posts by pickup end.
create index food_post_status_pickup_end_idx on food_post (status, pickup_end);

-- The allergens a post lists. No rows means "none", unless allergens_unknown is true.
create table food_post_allergen (
    food_post_id bigint      not null references food_post (id) on delete cascade,
    allergen     varchar(20) not null,

    primary key (food_post_id, allergen),
    constraint food_post_allergen_allergen_check
        check (allergen in ('MILK', 'EGGS', 'FISH', 'SHELLFISH', 'TREE_NUTS', 'PEANUTS', 'WHEAT', 'SOY', 'SESAME'))
);
