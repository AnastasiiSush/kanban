package com.anastasiia.kanban.web;

import com.anastasiia.kanban.domain.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Set;

public record CreateTaskRequest(
        @NotBlank @Size(max = 200) String title,
        @NotNull Priority priority,
        LocalDate deadline,
        Set<@NotBlank @Size(max = 50) String> tags
) {
    public Set<String> tagsOrEmpty() {
        return tags == null ? Set.of() : tags;
    }
}
