create table mediamanager.status
(
    id int unsigned auto_increment primary key,
    last_access         timestamp default CURRENT_TIMESTAMP null
);
