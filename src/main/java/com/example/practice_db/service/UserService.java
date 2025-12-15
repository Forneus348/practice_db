package com.example.practice_db.service;

import com.example.practice_db.entity.User;
import com.example.practice_db.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> findAll() {
        try {
            return userRepository.findAll();
        } catch (Exception exception) {
            System.err.println("Error fetching users: " + exception.getMessage());
            return List.of();
        }
    }

    public User findById(Long id) {
        try {
            return userRepository.findById(id).orElse(null);
        } catch (Exception exception) {
            System.err.println("Error finding user by id: " + exception.getMessage());
            return null;
        }
    }

    public User findByEmail(String email) {
        try {
            return userRepository.findByEmail(email).orElse(null);
        } catch (Exception exception) {
            System.err.println("Error finding user by email: " + exception.getMessage());
            return null;
        }
    }

    public boolean existsByEmail(String email) {
        try {
            return userRepository.existsByEmail(email);
        } catch (Exception exception) {
            System.err.println("Error checking email existence: " + exception.getMessage());
            return false;
        }
    }

    public User create(User user) {
        try {
            // Проверяем, существует ли пользователь с таким email
            if (userRepository.findByEmail(user.getEmail()).isPresent()) {
                return null;
            }

            // Устанавливаем дату регистрации
            user.setRegistrationDate(LocalDateTime.now());

            // Устанавливаем активность по умолчанию, если не указана
            if (user.getIsActive() == null) {
                user.setIsActive(true);
            }

            return userRepository.save(user);

        } catch (Exception exception) {
            System.err.println("Error creating user: " + exception.getMessage());
            return null;
        }
    }

    public User delete(Long id) {
        try {
            Optional<User> optionalUser = userRepository.findById(id);
            if (optionalUser.isEmpty()) {
                return null;
            }

            User user = optionalUser.get();
            userRepository.deleteById(id);
            return user;

        } catch (Exception exception) {
            System.err.println("Error deleting user: " + exception.getMessage());
            return null;
        }
    }

    @Transactional
    public User update(Long id, User userDetails) {
        try {
            User user = userRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

            // Обновляем только разрешенные поля
            if (userDetails.getName() != null) {
                user.setName(userDetails.getName());
            }

            if (userDetails.getPhone() != null) {
                user.setPhone(userDetails.getPhone());
            }

            if (userDetails.getPassword() != null && !userDetails.getPassword().isEmpty()) {
                user.setPassword(userDetails.getPassword());
            }

            if (userDetails.getIsActive() != null) {
                user.setIsActive(userDetails.getIsActive());
            }

            return userRepository.save(user);

        } catch (Exception exception) {
            System.err.println("Error updating user: " + exception.getMessage());
            return null;
        }
    }

    public List<User> findActiveUsers() {
        try {
            return userRepository.findAll().stream()
                    .filter(user -> Boolean.TRUE.equals(user.getIsActive()))
                    .toList();
        } catch (Exception exception) {
            System.err.println("Error finding active users: " + exception.getMessage());
            return List.of();
        }
    }
}
