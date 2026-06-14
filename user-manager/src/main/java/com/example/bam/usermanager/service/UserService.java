package com.example.bam.usermanager.service;

import com.example.bam.usermanager.dto.CreateBadgeRequest;
import com.example.bam.usermanager.dto.CreateUserRequest;
import com.example.bam.usermanager.entity.Badge;
import com.example.bam.usermanager.entity.User;
import com.example.bam.usermanager.messaging.UserEventPublisher;
import com.example.bam.usermanager.repository.BadgeRepository;
import com.example.bam.usermanager.repository.UserRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final BadgeRepository badgeRepository;
    private final UserEventPublisher userEventPublisher;

    public UserService(
            UserRepository userRepository,
            BadgeRepository badgeRepository,
            UserEventPublisher userEventPublisher
    ) {
        this.userRepository = userRepository;
        this.badgeRepository = badgeRepository;
        this.userEventPublisher = userEventPublisher;
    }

    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    public User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    public User createUser(CreateUserRequest request) {
        User user = saveNewUser(request);
        userEventPublisher.publish("USER_CREATED", user);
        return user;
    }

    private User saveNewUser(CreateUserRequest request) {
        User user = new User();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setEmail(request.email());
        user.setEmployeeNumber(request.employeeNumber());
        user.setRole(request.role());
        user.setActive(true);
        return userRepository.save(user);
    }

    @Transactional
    public List<User> importFromHr() {
        List<CreateUserRequest> hrUsers = List.of(
                new CreateUserRequest("Ava", "Nowak", "ava.nowak@example.com", "EMP-1001", "EMPLOYEE"),
                new CreateUserRequest("Maks", "Kowalski", "maks.kowalski@example.com", "EMP-1002", "FACILITY_MANAGER"),
                new CreateUserRequest("Lena", "Zielinska", "lena.zielinska@example.com", "EMP-1003", "VISITOR")
        );

        return hrUsers.stream()
                .map(request -> userRepository.findByEmployeeNumber(request.employeeNumber())
                        .orElseGet(() -> saveNewUser(request)))
                .peek(user -> userEventPublisher.publish("USER_IMPORTED", user))
                .toList();
    }

    public User setActive(Long id, boolean active) {
        User user = findUser(id);
        user.setActive(active);
        return userRepository.save(user);
    }

    public Badge createBadge(Long userId, CreateBadgeRequest request) {
        User user = findUser(userId);
        Badge badge = new Badge();
        badge.setBadgeNumber(request.badgeNumber());
        badge.setUserId(user.getId());
        badge.setActive(true);
        return badgeRepository.save(badge);
    }

    public Badge findBadge(String badgeNumber) {
        return badgeRepository.findByBadgeNumber(badgeNumber)
                .orElseThrow(() -> new IllegalArgumentException("Badge not found: " + badgeNumber));
    }
}
