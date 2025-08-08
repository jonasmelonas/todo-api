package com.example.todo.list.api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.example.todo.list.api.models.Todo;
import com.example.todo.list.api.models.User;

public interface TodoRepository extends JpaRepository<Todo, Integer> {
    Page<Todo> findByUser(User user, Pageable pageable);
}