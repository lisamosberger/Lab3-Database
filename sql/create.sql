drop database if exists gymdb;
Create database gymdb;
use gymdb;

create table instructor (
    id int auto_increment primary key,
    name varchar(50) not null ,
    phone varchar(12)not null
);

create table workout_class(
    id int auto_increment primary key,
    name varchar(50) not null ,
    weekday varchar(50) not null ,
    start_time time not null ,
    max_spots int check ( max_spots > 0 ) not null ,
    instructor_id int not null ,
    foreign key (instructor_id) references instructor(id)
);
