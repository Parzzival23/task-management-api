package com.task_management.task_api.repository;

import com.task_management.task_api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional; // <-- THIS is the correct import!

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Spring Boot automatically writes the SQL for this based on the word "findByUsername"
    Optional<User> findByUsername(String username);
}