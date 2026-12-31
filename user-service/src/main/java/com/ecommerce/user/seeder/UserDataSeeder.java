package com.ecommerce.user.seeder;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ecommerce.user.model.Users;
import com.ecommerce.user.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class UserDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // UserDataSeeder(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    //     this.userRepository = userRepository;
    //     this.passwordEncoder = passwordEncoder;
    // }

    @Override 
    public void run(String... args) {
        if (userRepository.count() == 0) {
            Users user = new Users();
            user.setEmail("admin@example.com");
            user.setPassword(passwordEncoder.encode("admin123"));
            user.setFirstName("Admin");
            user.setLastName("User");
            user.setUserType("A");
            user.setUserLogin("admin");
            user.setIsRoot("Y");
            user.setPhone("1234567890");
            userRepository.save(user);

            // UserProfile profile = new UserProfile();
            // profile.setProfileName("Admin Profile");
            // profile.setUser(user);
            // Save the profile or add it to the user's profiles list
            // userRepository.save(profile);
        }
    }
}
