package com.petcare.demo.auth.dto;

//import com.petcare.demo.user.entity.Role;
//import com.petcare.demo.user.entity.User;

import com.petcare.demo.user.entity.Role;
import com.petcare.demo.user.entity.User;

public record AuthResponse(
        String accessToken,
        String tokenType,
        UserResponse user
) {

    public record UserResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            String phone,
            Role role
    ) {

        public static UserResponse from(User user) {
            return new UserResponse(
                    user.getId(),
                    user.getFirstName(),
                    user.getLastName(),
                    user.getEmail(),
                    user.getPhone(),
                    user.getRole()
            );
        }
    }
}