# LAB 3: Gym
 
The purpose of this assignment is to practice mapping a relational database to Java objects and to understand 
how relationships between tables work in JPA (@ManyToMany, @ManyToOne, @OneToMany).

A gym with instructors, workout classes, members and bookings. Build with Java, Hibernate 7, HikariCP and MySQL.


## *Task 3:* Write the queries and answers
### Session on a specific day ordered by time
```sql
select * from workout_class
where weekday = 'Monday'
order by start_time;
```
*Output:*
| id | name | weekday | start\_time | max\_spots | instructor\_id |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Yoga | Monday | 09:00:00 | 15 | 1 |
| 2 | Spinning | Monday | 18:00:00 | 13 | 1 |

### Sessions with the instructors name (JOIN) 
```sql
select w.name as class_name,
       w.start_time as start_time,
       w.weekday as weekday,
       i.name as instructor from workout_class w
  join instructor i on w.instructor_id = i.id;
```
*Output:*
| class\_name | start\_time | weekday | instructor |
| :--- | :--- | :--- | :--- |
| Yoga | 09:00:00 | Monday | Ben |
| Spinning | 18:00:00 | Monday | Ben |
| Pilates | 08:00:00 | Tuesday | Ben |
| Boxing | 11:00:00 | Wednesday | Ben |

### Number of sessions per instructor (GROUP BY)
```sql
select i.name as instructor, count(w.id) as number_of_classes
from instructor i join workout_class w on i.id = w.instructor_id
group by i.id;
```
*Output:*
| instructor | number\_of\_classes |
| :--- | :--- |
| Ben | 4 |

### Instructors without any sessions (LEFT JOIN or subquery)

```sql 
select i.name as instructor
from instructor i
left join workout_class w on i.id = w.instructor_id
where w.id is null;
```
*Output:*
| instructor |
| :--- |
| Anna |


# Task 7: ALL SQL AND JAVA CODE

## 1. Database (sql/create.sql)
```sql
-- Task 1 (updated with member and booked):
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

```

## 2. Entities

### Instructor.java

```java
package com.lab3;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
@NamedEntityGraph(name = "instructor.withWorkoutClasses",
        attributeNodes = @NamedAttributeNode("workoutClasses"))
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String phone;

    @OneToMany(mappedBy = "instructor", cascade = CascadeType.ALL)
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void setWorkoutClasses(List<WorkoutClass> workoutClasses) {
        this.workoutClasses = workoutClasses;
    }

    public void addWorkoutClass(WorkoutClass workoutClass) {
        this.workoutClasses.add(workoutClass);
        workoutClass.setInstructor(this);
    }
}
```

### WorkoutClass.java
```java
package com.lab3;

import jakarta.persistence.*;

import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String weekday;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Column(name = "max_spots")
    private int maxSpots;

    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private Instructor instructor;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    @ManyToMany(mappedBy = "workoutClasses")
    private Set<Member> members = new HashSet<>();

    public Set<Member> getMembers(){
        return members;
    }

    public void setMembers(Set<Member> members){
        this.members = members;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }


}
```

### Member.java
```java
package com.lab3;

import jakarta.persistence.*;
import org.hibernate.annotations.AnyDiscriminatorImplicitValues;
import org.hibernate.jdbc.Work;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String email;

    @ManyToMany
    @JoinTable(name = "booking",
    joinColumns = @JoinColumn(name = "member_id"),
    inverseJoinColumns = @JoinColumn(name = "workout_class_id"))
    private Set<WorkoutClass> workoutClasses = new HashSet<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void setWorkoutClasses(Set<WorkoutClass> workoutClasses) {
        this.workoutClasses = workoutClasses;
    }

    public void addWorkoutclass(WorkoutClass workoutClass){
        this.workoutClasses.add(workoutClass);
        workoutClass.getMembers().add(this);
    }
}
```

## 3. Repository
 
### WorkoutClassRepository.java
```java
package com.lab3;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.boot.registry.classloading.spi.ClassLoaderService;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

public class WorkoutClassRepository {

    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    public WorkoutClass create (WorkoutClass workoutClass) {
        return inTransaction(em -> {
            em.persist(workoutClass);
            return workoutClass;
        });
    }

    public WorkoutClass findById(int id){
        try (var em = emf.createEntityManager()){
            return em.find(WorkoutClass.class, id);
        }
    }

    public List<WorkoutClass> findAll(int limit) {
        try (var em = emf.createEntityManager()){
            return em.createQuery("select w from WorkoutClass w", WorkoutClass.class)
                    .setMaxResults(limit)
                    .getResultList();
        }
    }

    public WorkoutClass update (WorkoutClass workoutClass){
        return inTransaction(em -> em.merge(workoutClass));
    }

    public void delete (int id) {
        inTransactionVoid(em -> {
            var workoutClass = em.find(WorkoutClass.class, id);
            if(workoutClass != null) {
                em.remove(workoutClass);
            }
        });
    }

    public List<WorkoutClass> findByWeekDay(String weekDay){
        try (var em = emf.createEntityManager()){
            return em.createQuery("select w from WorkoutClass w where " +
                    "w.weekday = :weekday order by w.startTime")
                    .setParameter("weekday", weekDay)
                    .getResultList();
        }
    }

    public void inTransactionVoid (Consumer<EntityManager> work) {
        try (EntityManager em = emf.createEntityManager()){
            var tx = em.getTransaction();
            try {
                tx.begin();

                work.accept(em);

                tx.commit();
            } catch (Exception e) {
                if (tx.isActive()){
                    tx.rollback();
                } throw e;
            }
        }
    }

    public <T> T inTransaction(Function<EntityManager, T> work) {
        try (EntityManager em = emf.createEntityManager()){
            var tx = em.getTransaction();
            try {
                tx.begin();

                T result = work.apply(em);

                tx.commit();
                return result;
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }
}
```

### MemberRepository.java
```java
package com.lab3;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.function.Function;

public class MemberRepository {

    private EntityManagerFactory emf;

    public MemberRepository(EntityManagerFactory emf){
        this.emf = emf;
    }

    public Member findbyId(int id) {
        try (var em = emf.createEntityManager()){
            return em.find(Member.class, id);
        }
    }

    public List<Member> findAll(){
        try (var em = emf.createEntityManager()){
            return em.createQuery("select m from Member m", Member.class)
                    .getResultList();
        }
    }

    public boolean bookClass(int memberId, int workoutClassId) {
        return inTransaction(em -> {
            var member = em.find(Member.class, memberId);
            var workoutClass = em.find(WorkoutClass.class, workoutClassId);

            if (member == null || workoutClass == null) {
                return false;
            }

            member.addWorkoutclass(workoutClass);
            return true;
        });
    }

    public List<WorkoutClass> findClassesByMember(int id) {
        try (var em = emf.createEntityManager()){
            return em.createQuery(
                    "select w from Member m join m.workoutClasses w where m.id" +
                            "= :memberId order by w.weekday, w.startTime",
                    WorkoutClass.class
            ).setParameter("memberId", id)
                    .getResultList();
        }
    }

    public <T> T inTransaction(Function<EntityManager, T> work) {
        try (EntityManager em = emf.createEntityManager()){
            var tx = em.getTransaction();
            try {
                tx.begin();

                T result = work.apply(em);

                tx.commit();
                return result;
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

}
```

## 4. Main (updated to VG requirements)

### Main.java
```java
    package com.lab3;

    import com.zaxxer.hikari.HikariConfig;
    import com.zaxxer.hikari.HikariDataSource;
    import jakarta.persistence.EntityManager;
    import jakarta.persistence.EntityManagerFactory;
    import jakarta.persistence.Persistence;
    import jakarta.persistence.PersistenceConfiguration;
    import org.hibernate.cfg.AvailableSettings;

    import java.time.LocalTime;

    public class Main {

        static void main () {
            HikariConfig hikariConfig = new HikariConfig();

            hikariConfig.setJdbcUrl(System.getenv("MYSQL_URL"));
            hikariConfig.setUsername(System.getenv("MYSQL_USER"));
            hikariConfig.setPassword(System.getenv("MYSQL_PASS"));

            hikariConfig.setMaximumPoolSize(10);
            hikariConfig.setMinimumIdle(2);

            try (HikariDataSource dataSource =
                         new HikariDataSource(hikariConfig)) {

                PersistenceConfiguration config = new PersistenceConfiguration("gym")
                        .managedClass(WorkoutClass.class)
                        .managedClass(Instructor.class)
                        .managedClass(Member.class)
                        .property("hibernate.show_sql", "true")
                        .property("hibernate.format_sql", "true")
                        .property("hibernate.highlight_sql", "true")
                        .property(AvailableSettings.JAKARTA_NON_JTA_DATASOURCE, dataSource);

                try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(config)) {

                    var repository = new WorkoutClassRepository(emf);

                    Instructor instructor;
                    try (EntityManager em = emf.createEntityManager()) {
                        instructor = em.find(Instructor.class, 1);
                    }


                    WorkoutClass basketball = new WorkoutClass();
                    basketball.setName("basketball");
                    basketball.setWeekday("Friday");
                    basketball.setInstructor(instructor);
                    basketball.setMaxSpots(14);
                    basketball.setStartTime(LocalTime.of(15, 00));
                    repository.create(basketball);
                    IO.println("Created completed, Id:" + basketball.getId());

                    var found = repository.findById(basketball.getId());
                    IO.println(print(found));

                    IO.println("All Classes: \n");
                    repository.findAll(10).forEach(wc -> IO.println(print(wc)));

                    IO.println("Classes on Monday: \n");
                    repository.findByWeekDay("Monday").forEach(wc -> IO.println(print(wc)));

                    basketball.setMaxSpots(20);
                    var updated = repository.update(basketball);
                    IO.println(print(updated));

                    repository.delete(basketball.getId());
                    IO.println(repository.findById(basketball.getId()));

                    var memberRepo = new MemberRepository(emf);

                    IO.println("All Members: \n");
                    memberRepo.findAll().forEach(m -> IO.println(m.getId() + " | " + m.getName() + " | " + m.getEmail() + " | "));

                    IO.println("Classes from Member with id = 3");
                    memberRepo.findClassesByMember(3).forEach(w -> IO.println(print(w)));

                    boolean booked = memberRepo.bookClass(3, 3);
                    IO.println("booked = " + booked);

                    IO.println("Classes from Member 3 after booking a new pass\n ");
                    memberRepo.findClassesByMember(3).forEach(w -> IO.println(print(w)));
                }
            }
        }
        private static String print (WorkoutClass wc) {
            return wc.getId() + " | Name:" + wc.getName() + " | Space:" + wc.getMaxSpots()
                    + " | Instructor: " + wc.getInstructor().getName() + " | start time:" + wc.getStartTime();

        }

    }
```

## Task 8: Write a SQL query for the numbers of booking
```sql
select w.name as class_name, count(b.member_id) as number_of_bookings
from workout_class w join booking b on w.id = b.workout_class_id
group by w.name;
```
*Output:*
| class\_name | number\_of\_bookings |
| :--- | :--- |
| Yoga | 2 |
| Spinning | 2 |
| Pilates | 1 |
| Boxing | 1 |






