-- Task 1:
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
    weekday varchar(50) not null check ( weekday in ('Monday', 'Tuesday','Wednesday','Thursday',
                                                    'Friday','Saturday','Sunday')),
    start_time time not null ,
    max_spots int check ( max_spots > 0 ) not null ,
    instructor_id int not null ,
    foreign key (instructor_id) references instructor(id)
);

-- Task 2:
insert into instructor (name, phone)
values ('Ben', '0784432345'),
       ('Anna','0794322154');

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Yoga', 'Monday','09:00', '15','1'),
       ('Spinning','Monday', '18:00', '13','1'),
       ('Pilates','Tuesday', '08:00', '20','2'),
       ('Boxing', 'Wednesday','11:00','5','2');


