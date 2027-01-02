create table organization (
    id              bigint generated always as identity primary key,
    type            varchar(20)  not null,
    name            varchar(200) not null,
    address         varchar(500) not null,
    area            varchar(100) not null,
    phone           varchar(40)  not null,
    approval_status varchar(20)  not null,

    constraint organization_type_check
        check (type in ('BUSINESS', 'PANTRY')),
    constraint organization_approval_status_check
        check (approval_status in ('PENDING', 'APPROVED', 'REJECTED'))
);

create index organization_approval_status_idx on organization (approval_status);

-- "user" is a reserved word in PostgreSQL.
create table app_user (
    id              bigint generated always as identity primary key,
    email           varchar(320) not null,
    password_hash   varchar(100) not null,
    role            varchar(20)  not null,
    organization_id bigint references organization (id),

    constraint app_user_email_key unique (email),
    constraint app_user_role_check
        check (role in ('MEMBER', 'ADMIN')),
    -- Admins belong to no organization; members always belong to one.
    constraint app_user_role_organization_check
        check ((role = 'ADMIN') = (organization_id is null))
);

create index app_user_organization_id_idx on app_user (organization_id);
