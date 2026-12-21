package com.joysistvi.recordingapp.service;

import com.joysistvi.recordingapp.model.User;
import com.joysistvi.recordingapp.repository.UserRepository;
import java.util.Collections;
import java.util.List;
import org.mindrot.jbcrypt.BCrypt;

public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public List<User> getAllActiveUsers() {
        return userRepository.findAllActive();
    }

    @Override
    public List<User> getAllArchivedUsers() {
        return userRepository.findAllArchived();
    }

    @Override
    public User findById(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return null;
        }
        return userRepository.findById(id);
    }

    @Override
    public boolean createUser(String username, String rawPassword, String email) {
        if (!hasValidNewUserInput(username, rawPassword, email)) {
            return false;
        }
        if (userRepository.findAnyByUsername(username.trim()) != null) {
            System.out.println("Validation Error: Username is already taken.");
            return false;
        }
        if (userRepository.findAnyByEmail(email.trim()) != null) {
            System.out.println("Validation Error: Email is already taken.");
            return false;
        }

        String hash = BCrypt.hashpw(rawPassword.trim(), BCrypt.gensalt());
        return userRepository.save(new User(username.trim(), hash, email.trim()));
    }

    @Override
    public boolean updateUser(int id, String username, String rawPassword, String email, String role) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }

        User current = userRepository.findById(id);
        if (current == null) {
            System.out.println("Validation Error: User ID " + id + " was not found.");
            return false;
        }
        if (!hasValidProfileInput(username, email, role)) {
            return false;
        }

        User usernameOwner = userRepository.findAnyByUsername(username.trim());
        if (usernameOwner != null && usernameOwner.getId() != id) {
            System.out.println("Validation Error: Username is already taken.");
            return false;
        }
        User emailOwner = userRepository.findAnyByEmail(email.trim());
        if (emailOwner != null && emailOwner.getId() != id) {
            System.out.println("Validation Error: Email is already taken.");
            return false;
        }

        String passwordHash = current.getPassword();
        if (rawPassword != null && !rawPassword.trim().isEmpty()) {
            if (rawPassword.trim().length() < 6) {
                System.out.println("Validation Error: Password must be at least 6 characters.");
                return false;
            }
            passwordHash = BCrypt.hashpw(rawPassword.trim(), BCrypt.gensalt());
        }

        User updated = new User(
                id,
                username.trim(),
                passwordHash,
                email.trim(),
                role.trim().toUpperCase(),
                current.isArchived()
        );
        return userRepository.update(updated);
    }

    @Override
    public boolean deleteUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.deleteById(id);
    }

    @Override
    public boolean archiveUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.archiveById(id);
    }

    @Override
    public boolean restoreUser(int id) {
        if (id <= 0) {
            System.out.println("Validation Error: User ID must be greater than 0.");
            return false;
        }
        return userRepository.restoreById(id);
    }

    @Override
    public List<User> searchUsers(String keyword) {
        if (isBlank(keyword)) {
            System.out.println("Validation Error: Search keyword cannot be blank.");
            return Collections.emptyList();
        }
        return userRepository.searchByUsername(keyword.trim());
    }

    @Override
    public User loginUser(String username, String candidatePassword) {
        if (isBlank(username)) {
            System.out.println("Validation Error: Username is required to log in.");
            return null;
        }
        if (candidatePassword == null || candidatePassword.isEmpty()) {
            System.out.println("Validation Error: Password is required to log in.");
            return null;
        }

        User user = userRepository.findByUsername(username.trim());
        if (user == null) {
            return null;
        }

        try {
            return BCrypt.checkpw(candidatePassword, user.getPassword()) ? user : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private boolean hasValidNewUserInput(String username, String rawPassword, String email) {
        if (isBlank(username)) {
            System.out.println("Validation Error: Username is required.");
            return false;
        }
        if (!hasValidEmail(email)) {
            return false;
        }
        if (rawPassword == null || rawPassword.trim().length() < 6) {
            System.out.println("Validation Error: Password must be at least 6 characters.");
            return false;
        }
        return true;
    }

    private boolean hasValidProfileInput(String username, String email, String role) {
        if (isBlank(username)) {
            System.out.println("Validation Error: Username is required.");
            return false;
        }
        if (!hasValidEmail(email)) {
            return false;
        }
        if (isBlank(role)) {
            System.out.println("Validation Error: Role is required.");
            return false;
        }
        String normalized = role.trim().toUpperCase();
        if (!normalized.equals("ADMIN") && !normalized.equals("USER")) {
            System.out.println("Validation Error: Role must be ADMIN or USER.");
            return false;
        }
        return true;
    }

    private boolean hasValidEmail(String email) {
        if (isBlank(email) || !email.contains("@")) {
            System.out.println("Validation Error: Valid email is required.");
            return false;
        }
        return true;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
