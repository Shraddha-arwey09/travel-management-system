
package com.example.travelmanagementsystem.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginRequest {

    // Email entered by the user during login
    private String email;

    // Password entered by the user during login
    private String password;
}
