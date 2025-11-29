package com.rcoem.sms.intefaces;

import com.rcoem.sms.application.dto.JwtResponse;
import com.rcoem.sms.application.dto.UserDetails;
import com.rcoem.sms.application.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {
    @Autowired
    UserService userService;

    @CrossOrigin(origins = "*")
    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody UserDetails userDetails) {
        try {
            UserDetails insertedUserDetails = userService.registerUser(userDetails);
            return ResponseEntity.created(URI.create("/users/" + insertedUserDetails.getId())).body(insertedUserDetails);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @CrossOrigin(origins = "*")
    @PostMapping("/sign-in")
    public ResponseEntity<?> signInUser(@RequestBody UserDetails userDetails) {
        try {
            JwtResponse jwtResponse = userService.signInUser(userDetails.getEmail(), userDetails.getPassword());
            return ResponseEntity.ok(jwtResponse);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.status(401).body(error);
        }
    }

    @CrossOrigin(origins = "*")
    @GetMapping("/me")
    public ResponseEntity<UserDetails> getCurrentUser(Authentication authentication) {
        try {
            String userId = authentication.getName();
            UserDetails userDetails = userService.getUserDetails(userId);
            return ResponseEntity.ok(userDetails);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @CrossOrigin(origins = "*")
    @PutMapping("/me")
    public ResponseEntity<UserDetails> updateCurrentUser(Authentication authentication, @RequestBody UserDetails userDetails) {
        try {
            String userId = authentication.getName();
            UserDetails updatedUser = userService.updateUserDetails(userId, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}
