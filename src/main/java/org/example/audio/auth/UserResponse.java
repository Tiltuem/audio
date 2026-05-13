package org.example.audio.auth;

import org.example.audio.user.AppUser;

public record UserResponse(Long id, String username) {

    public static UserResponse from(AppUser user) {
        return new UserResponse(user.getId(), user.getUsername());
    }
}
