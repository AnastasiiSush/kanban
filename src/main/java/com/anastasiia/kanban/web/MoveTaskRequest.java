package com.anastasiia.kanban.web;

import com.anastasiia.kanban.domain.Status;
import jakarta.validation.constraints.NotNull;

public record MoveTaskRequest(@NotNull Status status) {
}
