package com.anastasiia.kanban.storage;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterEach;

import java.util.UUID;

class JpaTaskRepositoryTest extends TaskRepositoryContractTest {

    private EntityManagerFactory factory;

    @Override
    protected TaskRepository createRepository() {
        var database = new Database("jdbc:h2:mem:" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1", "sa", "");
        database.initSchema();
        factory = JpaTaskRepository.createFactory(database);
        return new JpaTaskRepository(factory);
    }

    @AfterEach
    void closeFactory() {
        factory.close();
    }
}