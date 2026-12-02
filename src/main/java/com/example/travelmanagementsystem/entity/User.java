
package com.example.travelmanagementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // User's full name
    @Column(nullable = false)
    private String name;

    // Each user must have a unique email
    @Column(nullable = false, unique = true)
    private String email;

    // Store the encoded password, never plain-text passwords
    @Column(nullable = false)
    private String password;

    // Default role for newly registered users
    @Column(nullable = false)
    private String role = "USER";
}
