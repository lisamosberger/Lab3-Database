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
            private static String print (WorkoutClass wc){
                return wc.getId() + " | Name:" + wc.getName() + " | Space:" + wc.getMaxSpots()
                        + " | Instructor: " + wc.getInstructor().getName() + " | start time:" + wc.getStartTime();

            }

    }
