package com.anastasiia.kanban.storage;

import com.anastasiia.kanban.domain.Task;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceConfiguration;

import java.util.List;
import java.util.UUID;

public class JpaTaskRepository implements TaskRepository {

    private final EntityManagerFactory factory;

    public JpaTaskRepository(EntityManagerFactory factory) {
        this.factory = factory;
    }

    public static EntityManagerFactory createFactory(Database database) {
        return new PersistenceConfiguration("kanban")
                .managedClass(TaskEntity.class)
                .property(PersistenceConfiguration.JDBC_URL, database.url())
                .property(PersistenceConfiguration.JDBC_USER, database.user())
                .property(PersistenceConfiguration.JDBC_PASSWORD, database.password())
                .property("hibernate.hbm2ddl.auto", "validate")
                .createEntityManagerFactory();
    }

    @Override
    public List<Task> findAll() {
        try (EntityManager em = factory.createEntityManager()) {
            return em.createQuery("SELECT t FROM TaskEntity t ORDER BY t.seq", TaskEntity.class)
                    .getResultList()
                    .stream()
                    .map(TaskEntity::toDomain)
                    .toList();
        }
    }

    @Override
    public void save(Task task) {
        factory.runInTransaction(em -> em.merge(TaskEntity.fromDomain(task)));
    }

    @Override
    public void deleteById(UUID id) {
        factory.runInTransaction(em -> {
            TaskEntity entity = em.find(TaskEntity.class, id);
            if (entity != null) {
                em.remove(entity);
            }
        });
    }
}