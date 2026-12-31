package com.ecommerce.user.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.ecommerce.user.dto.UserData;
import com.ecommerce.user.dto.UserList;
import com.ecommerce.user.model.Users;
import com.ecommerce.user.model.UserProfile;
import com.ecommerce.user.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("")
    @PreAuthorize("hasRole('A')")
    public Page<UserList> getAllUsers(@RequestParam Map<String, String> params, Pageable pageable) {
        return userService.getAllUsers(params, pageable);
    }

    @GetMapping("/{id}")
    public Map<String, Object> getUsersById(@PathVariable Long id) {
        UserData user = userService.getUsersById(id);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", user.id());
        response.put("userData", user);
        return response;
    }

    @PutMapping("/update/{userId}")
    public ResponseEntity<Map<String, Object>> updateUser(@PathVariable Long userId, @Valid @RequestBody Users user) {
        return new ResponseEntity<>(userService.updateUser(userId, user), HttpStatus.OK);
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> createUser(@Valid @RequestBody Users user) {
        Map<String, Object> savedUser = userService.createUser(user);
        return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
    }

    @GetMapping("/profiles")
    public ResponseEntity<?> getProfiles(Pageable pageable, @RequestParam Map<String, String> params) {
        return ResponseEntity.ok(userService.getProfiles(pageable, params));
    }

    @PutMapping("/update/{userId}/profile/{profileId}")
    public ResponseEntity<Map<String, Object>> updateProfile(@PathVariable Long userId, @PathVariable Long profileId,
            @Valid @RequestBody UserProfile profileData) {
        Map<String, Object> savedProfile = userService.updateUserProfile(userId, profileId, profileData);
        return new ResponseEntity<>(savedProfile, HttpStatus.CREATED);
    }

    @GetMapping("/profiles/{profileId}/setAsDefaut")
    public ResponseEntity<Map<String, Object>> setDefaultProfile(@PathVariable Long profileId) {
        return ResponseEntity.ok(userService.setAsDefaut(profileId));
    }
}