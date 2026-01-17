package com.demo.jwt.auth.dto;

import lombok.Data;

@Data
public class UserDTO {

    private Long id;

    private String username;

    private String email;

    private Boolean enabled;

    private String role;
}
