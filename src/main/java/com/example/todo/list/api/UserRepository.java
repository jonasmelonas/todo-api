package com.example.todo.list.api;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.example.todo.list.api.models.User;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    
}
