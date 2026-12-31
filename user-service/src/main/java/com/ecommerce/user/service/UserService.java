package com.ecommerce.user.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.BeanUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.ecommerce.user.dto.UserData;
import com.ecommerce.user.dto.UserList;
import com.ecommerce.user.model.Users;
import com.ecommerce.user.model.UserProfile;
import com.ecommerce.user.repository.UserProfileRepository;
import com.ecommerce.user.repository.UserRepository;
import com.ecommerce.user.utility.UserProfileSpecification;
import com.ecommerce.user.utility.UserSpecification;
import com.ecommerce.user.utility.UserUtility;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final UserProfileRepository userProfileRepository;
    private final PasswordEncoder passwordEncoder;
    private final CommonUserService commonUserService;

    private String userType = "C";

    public UserService(UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            UserProfileRepository userProfileRepository,
            CommonUserService commonUserService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.userProfileRepository = userProfileRepository;
        this.commonUserService = commonUserService;
    }

    public Map<String, Object> createUser(Users user) {
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already exists");
        }

        if (!user.getPassword().equals(user.getPassword2())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password2 is not matched");
        }

        String type = user.getUserType() != null && !user.getUserType().isBlank() ? user.getUserType() : this.userType;
        user.setUserType(type);

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);

        Map<String, Object> response = new LinkedHashMap<>();
        // if (user.getUserType().equals("C")) {
        //     body = commonUserService.login(savedUser);
        // }
        response.put("message", "Successfully Registered");

        return response;
    }

    public Map<String, Object> updateUser(Long userId, Users user) {

        if (!UserUtility.getUserType("A") && !UserUtility.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this user");
        }

        if (user.getEmail() == null) {
            throw new ResponseStatusException(HttpStatus.NOT_ACCEPTABLE, "Email can not be blank");
        }

        Users existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getPassword() != null && !user.getPassword().isBlank()) {
            if (user.getPassword2() == null || !user.getPassword().equals(user.getPassword2())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password and confirm password do not match");
            }
            existingUser.setPassword(passwordEncoder.encode(user.getPassword()));
        }

        BeanUtils.copyProperties(user, existingUser, "id", "password", "userType", "isRoot", "profiles");

        if (user.getProfiles() != null && user.getUpdateProfile() != null
                && Boolean.TRUE.equals(user.getUpdateProfile())) {
            List<UserProfile> profiles = user.getProfiles().stream().map(p -> {
                return p;
            }).toList();
            existingUser.updateProfiles(profiles);
        }

        Users savedUser = userRepository.save(existingUser);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", savedUser.getId());
        response.put("message", "Successfully updated");
        return response;
    }

    public Map<String, Object> updateUserProfile(Long userId, Long profileId, UserProfile profileData) {

        if (!UserUtility.getUserType("A") && !UserUtility.getUserId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not authorized to update this user");
        }

        UserProfile existingProfile = userProfileRepository.findById(profileId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found"));

        BeanUtils.copyProperties(profileData, existingProfile, "id", "user");
        userProfileRepository.save(existingProfile);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("userId", userId);
        response.put("profileId", profileId);
        response.put("message", "Profile successfully updated.");

        return response;
    }

    public Page<UserList> getAllUsers(
            Map<String, String> params,
            Pageable pageable) {

        Specification<Users> specification = UserSpecification.filterUsers(params);

        Page<UserList> users = userRepository.findBy(
                specification,
                query -> query.as(UserList.class).page(pageable));

        return users;
    }

    @Transactional(readOnly = true)
    public UserData getUsersById(Long id) {
        Long currentUserId = UserUtility.getUserId();

        if (!UserUtility.getUserType("A")) {
            if (id != currentUserId) {
                throw new AccessDeniedException("You are not authorized to view other users' data");
            }
        }

        Users user = userRepository.getReferenceById(id);
        UserData userData = commonUserService.fiterUserData(user);

        return userData;
    }

    public Object getProfiles(Pageable pageable, Map<String, String> params) {
        Long profileId = params.get("profileId") != null ? Long.valueOf(params.get("profileId")) : null;
        Boolean isSelected = params.get("isSelected") != null ? Boolean.valueOf(params.get("isSelected")) : null;

        if (profileId != null) {
            List<UserProfile> list = userProfileRepository.findWithFilters(profileId, isSelected);
            if (list.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Profile not found");
            }
            return list.get(0);
        }
        Specification<UserProfile> specification = UserProfileSpecification.filterProfiles(params);

        return userProfileRepository.findAll(specification, pageable);
    }

    @Transactional
    public Map<String, Object> setAsDefaut(Long profileId) {
        Long currentUserId = UserUtility.getUserId();

        userProfileRepository.deselectAllProfiles(currentUserId);
        int updated = userProfileRepository.selectProfile(profileId, currentUserId);

        Map<String, Object> res = new LinkedHashMap<>();

        if (updated > 0) {
            res.put("message", "Default profile update successfully.");
            return res;
        }

        res.put("message", "Something went wrong.");
        return res;
    }
}