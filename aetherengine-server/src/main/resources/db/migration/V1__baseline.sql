create table rooms (
    room_id varchar(64) primary key,
    name varchar(120) not null,
    max_players integer not null,
    created_at timestamp not null
);

create table sessions (
    session_id varchar(64) primary key,
    room_id varchar(64) not null,
    lifecycle varchar(32) not null,
    connected_players integer not null default 0,
    created_at timestamp not null,
    started_at timestamp null,
    ended_at timestamp null,
    constraint fk_sessions_room foreign key (room_id) references rooms (room_id)
);

create index idx_sessions_room_id on sessions (room_id);
create index idx_sessions_lifecycle on sessions (lifecycle);

