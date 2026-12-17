package com.anastasiia.kanban.storage;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

interface TaskEntityRepository extends JpaRepository<TaskEntity, UUID> {
}