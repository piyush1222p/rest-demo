-- we don't know how to generate root <with-no-name> (class Root) :(

create table tags
(
    id   int auto_increment
        primary key,
    name varchar(50) not null,
    constraint name
        unique (name)
);

create table users
(
    id       int auto_increment
        primary key,
    name     varchar(100)                not null,
    age      int                         not null,
    password varchar(255) default ''     not null,
    role     varchar(50)  default 'USER' not null
);

create table posts
(
    id         int auto_increment
        primary key,
    title      varchar(255)                       not null,
    content    text                               null,
    created_at datetime default CURRENT_TIMESTAMP null,
    user_id    int                                not null,
    constraint fk_posts_user
        foreign key (user_id) references users (id)
);

create table post_tags
(
    post_id int not null,
    tag_id  int not null,
    primary key (post_id, tag_id),
    constraint fk_post_tags_post
        foreign key (post_id) references posts (id),
    constraint fk_post_tags_tag
        foreign key (tag_id) references tags (id)
);

create table profiles
(
    id         int auto_increment
        primary key,
    bio        varchar(500) null,
    avatar_url varchar(255) null,
    user_id    int          not null,
    constraint user_id
        unique (user_id),
    constraint fk_profiles_user
        foreign key (user_id) references users (id)
);

create table refresh_tokens
(
    id          int auto_increment
        primary key,
    token       varchar(255)         not null,
    expiry_date datetime(6)          not null,
    revoked     tinyint(1) default 0 not null,
    user_id     int                  not null,
    constraint token
        unique (token),
    constraint fk_refresh_tokens_user
        foreign key (user_id) references users (id)
            on delete cascade
);

