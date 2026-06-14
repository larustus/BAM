package com.example.bam.usermanager.controller;

import com.example.bam.usermanager.dto.CreateBadgeRequest;
import com.example.bam.usermanager.dto.CreateUserRequest;
import com.example.bam.usermanager.dto.SetActiveRequest;
import com.example.bam.usermanager.entity.Badge;
import com.example.bam.usermanager.entity.User;
import com.example.bam.usermanager.service.UserService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public List<User> getUsers() {
        return userService.findAllUsers();
    }

    @GetMapping("/users/{id}")
    public User getUser(@PathVariable Long id) {
        return userService.findUser(id);
    }

    @PostMapping("/users")
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody CreateUserRequest request) {
        return userService.createUser(request);
    }

    @PostMapping("/users/import-from-hr")
    public List<User> importFromHr() {
        return userService.importFromHr();
    }

    @PutMapping("/users/{id}/active")
    public User setActive(@PathVariable Long id, @RequestBody SetActiveRequest request) {
        return userService.setActive(id, request.active());
    }

    @PostMapping("/users/{id}/badges")
    @ResponseStatus(HttpStatus.CREATED)
    public Badge createBadge(@PathVariable Long id, @RequestBody CreateBadgeRequest request) {
        return userService.createBadge(id, request);
    }

    @GetMapping("/badges/{badgeNumber}")
    public Badge getBadge(@PathVariable String badgeNumber) {
        return userService.findBadge(badgeNumber);
    }
}
