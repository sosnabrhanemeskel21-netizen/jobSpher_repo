package com.jobSpher.jobSpher.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.jobSpher.jobSpher.model.ManualPayment;
import com.jobSpher.jobSpher.model.User;
import com.jobSpher.jobSpher.repository.UserRepository;
import com.jobSpher.jobSpher.service.FileStorageService;
import com.jobSpher.jobSpher.service.PaymentService;

/**
 * Payment controller for manual payment uploads
 */
@RestController
@RequestMapping("/api/payments")
@CrossOrigin(origins = "http://localhost:3000")
public class PaymentController {
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private UserRepository userRepository;
    
    private static final String[] ALLOWED_TYPES = {"image/", "application/pdf"};
    
    @PostMapping("/upload")
    public ResponseEntity<Map<String, Object>> uploadPayment(
            @RequestParam("file") MultipartFile file,
            @RequestParam("referenceNumber") String referenceNumber) {
        
        User employer = getCurrentUserFromContext();
        
        // Validate file type
        if (!fileStorageService.isValidFileType(file, ALLOWED_TYPES)) {
            throw new RuntimeException("Invalid file type. Only images and PDFs are allowed.");
        }
        
        String filePath;
        try {
            filePath = fileStorageService.storeFile(file, "payments");
        } catch (java.io.IOException e) {
            throw new RuntimeException("Failed to store file: " + e.getMessage());
        }
        ManualPayment payment = paymentService.uploadPayment(employer, filePath, referenceNumber);
        
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Payment proof uploaded successfully. Admin will verify within 24-48 hours.");
        response.put("paymentId", payment.getId());
        response.put("status", payment.getStatus());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getPaymentStatus() {
        User employer = getCurrentUserFromContext();
        ManualPayment latestPayment = paymentService.getLatestPaymentByEmployer(employer);
        
        Map<String, Object> response = new HashMap<>();
        if (latestPayment != null) {
            response.put("status", latestPayment.getStatus());
            response.put("uploadDate", latestPayment.getUploadDate());
            response.put("adminNotes", latestPayment.getAdminNotes());
        } else {
            response.put("status", "NO_PAYMENT");
            response.put("message", "No payment proof uploaded yet");
        }
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/my")
    public ResponseEntity<List<ManualPayment>> getMyPayments() {
        User employer = getCurrentUserFromContext();
        List<ManualPayment> payments = paymentService.getPaymentsByEmployer(employer);
        return ResponseEntity.ok(payments);
    }
    
    private User getCurrentUserFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

