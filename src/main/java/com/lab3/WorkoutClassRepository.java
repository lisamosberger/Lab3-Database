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
                if (!tx.isActive()){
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
                if (!tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

}
