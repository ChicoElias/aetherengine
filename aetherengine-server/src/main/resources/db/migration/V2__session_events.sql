create table session_events (
    event_id varchar(64) primary key,
    room_id varchar(64) not null,
    session_id varchar(64) not null,
    player_id varchar(64) null,
    event_type varchar(80) not null,
    payload_json clob not null,
    payload_summary varchar(220) not null,
    created_at timestamp not null,
    constraint fk_session_events_session foreign key (session_id) references sessions (session_id)
);

create index idx_session_events_session_created_at on session_events (session_id, created_at desc);

