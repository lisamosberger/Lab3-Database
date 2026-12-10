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
                if (!tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

}
