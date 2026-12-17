package com.anastasiia.kanban.web;

import com.anastasiia.kanban.domain.Status;

import java.util.List;
import java.util.Map;

public record BoardResponse(String name, Map<Status, List<TaskResponse>> columns) {
}
