package com.tripnest.service;

import com.tripnest.entity.Role;
import com.tripnest.entity.User;
import com.tripnest.enums.RoleName;
import com.tripnest.enums.Gender;
import java.time.LocalDate;
import com.tripnest.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleService roleService;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleService roleService,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roleService = roleService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public User registerUser(
            String firstName,
            String lastName,
            String email,
            String phone,
            String password
    ) {

        email = email.trim().toLowerCase();
        phone = phone.trim();

        validateRegistration(
                firstName,
                lastName,
                email,
                phone,
                password
        );

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException(
                    "Email is already registered."
            );
        }

        if (userRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException(
                    "Phone number is already registered."
            );
        }

        Role userRole =
                roleService.getRole(RoleName.ROLE_USER);

        User user = new User();

        user.setFirstName(firstName.trim());
        user.setLastName(lastName.trim());
        user.setEmail(email);
        user.setPhone(phone);

        user.setPassword(
                passwordEncoder.encode(password)
        );

        user.setEnabled(true);

        user.getRoles().add(userRole);

        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUserById(Long id) {

        return userRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found."
                        )
                );
    }

    @Transactional(readOnly = true)
    public User getUserByEmail(String email) {

        return userRepository
                .findByEmailIgnoreCase(email)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User not found."
                        )
                );
    }

    @Transactional
    public User updateProfile(String email, String firstName, String lastName, String phone, Gender gender, LocalDate dateOfBirth) {
        User user = getUserByEmail(email);
        firstName = firstName == null ? "" : firstName.trim();
        lastName = lastName == null ? "" : lastName.trim();
        phone = phone == null ? "" : phone.trim();
        if (firstName.isBlank() || lastName.isBlank()) throw new IllegalArgumentException("First name and last name are required.");
        if (!phone.matches("^[0-9+ -]{10,20}$")) throw new IllegalArgumentException("Enter a valid phone number.");
        if (dateOfBirth != null && dateOfBirth.isAfter(LocalDate.now())) throw new IllegalArgumentException("Date of birth cannot be in the future.");
        userRepository.findByPhone(phone).ifPresent(existing -> {
            if (!existing.getId().equals(user.getId())) throw new IllegalArgumentException("Phone number is already registered.");
        });
        user.setFirstName(firstName); user.setLastName(lastName); user.setPhone(phone);
        user.setGender(gender); user.setDateOfBirth(dateOfBirth);
        return userRepository.save(user);
    }

    @Transactional
    public void changePassword(String email, String currentPassword, String newPassword, String confirmPassword) {
        User user = getUserByEmail(email);
        if (!passwordEncoder.matches(currentPassword, user.getPassword())) throw new IllegalArgumentException("Current password is incorrect.");
        if (newPassword == null || newPassword.length() < 8) throw new IllegalArgumentException("New password must contain at least 8 characters.");
        if (!newPassword.equals(confirmPassword)) throw new IllegalArgumentException("New password and confirmation do not match.");
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Transactional
    public User enableUser(Long id) {

        User user = getUserById(id);

        user.setEnabled(true);

        return userRepository.save(user);
    }

    @Transactional
    public User disableUser(Long id) {

        User user = getUserById(id);

        user.setEnabled(false);

        return userRepository.save(user);
    }

    private void validateRegistration(
            String firstName,
            String lastName,
            String email,
            String phone,
            String password
    ) {

        if (firstName == null || firstName.isBlank()) {
            throw new IllegalArgumentException(
                    "First name is required."
            );
        }

        if (lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException(
                    "Last name is required."
            );
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        if (phone == null || phone.isBlank()) {
            throw new IllegalArgumentException(
                    "Phone number is required."
            );
        }
        if (!phone.matches("^[0-9+ -]{10,20}$")) {
            throw new IllegalArgumentException("Enter a valid phone number.");
        }
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters."
            );
        }
    }
}