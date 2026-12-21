package com.hospital.service;

import com.hospital.exception.UnauthorizedException;
import com.hospital.model.person.Permission;
import com.hospital.model.person.Role;
import com.hospital.model.person.User;
import java.time.LocalDateTime;
import java.util.Objects;

public final class Session {
    private final User user;
    private final LocalDateTime loginTime;
    private boolean valid = true;

    public Session(User user) {
        this.user = Objects.requireNonNull(user);
        this.loginTime = LocalDateTime.now();
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getLoginTime() {
        return loginTime;
    }

    public Role getRole() {
        return user.getRole();
    }

    public boolean isValid() {
        return valid && user.isActive();
    }

    public boolean can(Permission permission) {
        return isValid() && permission != null && user.hasPermission(permission);
    }

    public void invalidate() {
        valid = false;
    }

    public void require(Permission permission) throws UnauthorizedException {
        if (!can(permission)) {
            throw new UnauthorizedException("Your role is not allowed to perform this operation.");
        }
    }
}
