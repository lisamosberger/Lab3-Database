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

-- Task 8
create table member (
                        id int auto_increment primary key ,
                        name varchar(50) not null ,
                        email varchar(50) not null unique
);

create table booking (
                         member_id int not null,
                         workout_class_id int not null,
                         primary key (member_id, workout_class_id),
                         foreign key (member_id) references member (id),
                         foreign key (workout_class_id) references workout_class(id)
);

-- Task 2:
insert into instructor (name, phone)
values ('Ben', '0784432345'),
       ('Anna','0794322154');

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Yoga', 'Monday','09:00', '15','1'),
       ('Spinning','Monday', '18:00', '13','1'),
       ('Pilates','Tuesday', '08:00', '20','1'),
       ('Boxing', 'Wednesday','11:00','5','1');

insert into member( name, email)
values ('Lisa', 'lisa@gmail.com'),
       ('Toby','toby@gmail.com'),
       ('Tomas','tomas@gmail.com'),
       ('Laura','laura@gmail.com');

insert into booking(member_id, workout_class_id)
values (1,1),
       (4,2),
       (2,1),
       (4,3),
       (3,4),
       (2,2);

select w.name as class_name, count(b.member_id) as number_of_bookings
from workout_class w join booking b on w.id = b.workout_class_id
group by w.name;


-- Task 3:
select * from workout_class
where weekday = 'Monday'
order by start_time;

select w.name as class_name, w.start_time as start_time, w.weekday as weekday, i.name as instructor from workout_class w
join instructor i on w.instructor_id = i.id;

select i.name as instructor, count(w.id) as number_of_classes
from instructor i join workout_class w on i.id = w.instructor_id
group by i.id;

select i.name as instructor
from instructor i
left join workout_class w on i.id = w.instructor_id
where w.id is null;
