package com.anastasiia.kanban.storage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(SpringDataTaskRepository.class)
class SpringDataTaskRepositoryTest extends TaskRepositoryContractTest {

    @Autowired
    private TaskEntityRepository entities;

    @Autowired
    private SpringDataTaskRepository repository;

    @Override
    protected TaskRepository createRepository() {
        entities.deleteAll();
        return repository;
    }
}