package com.hospital.smart_hospital.patterns.factory;

import com.hospital.smart_hospital.models.User;

/**
 * Factory Pattern - Creates different user types
 */
public interface UserFactory {
    User createUser(String username, String email, String password);
}
