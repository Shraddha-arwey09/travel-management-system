
package com.example.travelmanagementsystem.repository;

import com.example.travelmanagementsystem.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

// Repository for database operations related to users
public interface UserRepository extends JpaRepository<User, Long> {

    // Find a registered user using their email address
    Optional<User> findByEmail(String email);
}
