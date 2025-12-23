package com.jobSpher.jobSpher.controller;

import com.jobSpher.jobSpher.model.User;
import com.jobSpher.jobSpher.repository.UserRepository;
import com.jobSpher.jobSpher.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * User controller for user profile and notifications
 */
@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:3000")
public class UserController {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser() {
        User user = getCurrentUserFromContext();
        return ResponseEntity.ok(user);
    }
    
    @PutMapping("/me")
    public ResponseEntity<User> updateCurrentUser(@Valid @RequestBody User userUpdate) {
        User user = getCurrentUserFromContext();
        user.setFirstName(userUpdate.getFirstName());
        user.setLastName(userUpdate.getLastName());
        user.setPhoneNumber(userUpdate.getPhoneNumber());
        user.setAddress(userUpdate.getAddress());
        user = userRepository.save(user);
        return ResponseEntity.ok(user);
    }
    
    @GetMapping("/notifications")
    public ResponseEntity<Page<com.jobSpher.jobSpher.model.Notification>> getNotifications(Pageable pageable) {
        User user = getCurrentUserFromContext();
        Page<com.jobSpher.jobSpher.model.Notification> notifications = 
            notificationService.getUserNotifications(user, pageable);
        return ResponseEntity.ok(notifications);
    }
    
    @GetMapping("/notifications/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount() {
        User user = getCurrentUserFromContext();
        long count = notificationService.getUnreadCount(user);
        Map<String, Long> response = new HashMap<>();
        response.put("count", count);
        return ResponseEntity.ok(response);
    }
    
    @PutMapping("/notifications/{id}/read")
    public ResponseEntity<com.jobSpher.jobSpher.model.Notification> markAsRead(@PathVariable Long id) {
        User user = getCurrentUserFromContext();
        com.jobSpher.jobSpher.model.Notification notification = notificationService.markAsRead(id, user);
        return ResponseEntity.ok(notification);
    }
    
    private User getCurrentUserFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

