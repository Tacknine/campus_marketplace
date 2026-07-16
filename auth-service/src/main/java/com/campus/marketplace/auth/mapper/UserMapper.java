package com.campus.marketplace.auth.mapper;

import com.campus.marketplace.auth.dto.response.UserResponse;
import com.campus.marketplace.auth.entity.Role;
import com.campus.marketplace.auth.entity.User;
import java.util.ArrayList;
import java.util.List;

public class UserMapper {

    public static UserResponse toUserResponse(User user) {
        if (user == null) {
            return null;
        }

        List<String> roles = new ArrayList<>();
        if (user.getRoles() != null) {
            for (Role role : user.getRoles()) {
                roles.add(role.getName());
            }
        }

        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                roles
        );
    }
}
