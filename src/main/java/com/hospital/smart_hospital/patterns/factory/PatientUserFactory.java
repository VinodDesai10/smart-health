package com.hospital.smart_hospital.patterns.factory;

import com.hospital.smart_hospital.models.User;

/**
 * Concrete Factory: Patient User Creation
 */
public class PatientUserFactory implements UserFactory {
    @Override
    public User createUser(String username, String email, String password) {
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(password);
        user.setUserType("PATIENT");
        user.setActive(true);
        return user;
    }
}
