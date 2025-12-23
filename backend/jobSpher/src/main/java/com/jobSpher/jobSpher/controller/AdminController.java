package com.jobSpher.jobSpher.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.jobSpher.jobSpher.dto.PaymentVerificationRequest;
import com.jobSpher.jobSpher.model.Job;
import com.jobSpher.jobSpher.model.ManualPayment;
import com.jobSpher.jobSpher.model.User;
import com.jobSpher.jobSpher.repository.UserRepository;
import com.jobSpher.jobSpher.service.JobService;
import com.jobSpher.jobSpher.service.PaymentService;

import jakarta.validation.Valid;

/**
 * Admin controller for payment verification and job approval
 */
@RestController
@RequestMapping("/api/admin")
@CrossOrigin(origins = "http://localhost:3000")
public class AdminController {
    
    @Autowired
    private PaymentService paymentService;
    
    @Autowired
    private JobService jobService;
    
    @Autowired
    private UserRepository userRepository;
    
    @GetMapping("/payments")
    public ResponseEntity<List<ManualPayment>> getPendingPayments() {
        List<ManualPayment> payments = paymentService.getPendingPayments();
        return ResponseEntity.ok(payments);
    }
    
    @GetMapping("/payments/{id}")
    public ResponseEntity<ManualPayment> getPaymentById(@PathVariable Long id) {
        ManualPayment payment = paymentService.getPaymentById(id);
        return ResponseEntity.ok(payment);
    }
    
    @PutMapping("/payments/{id}/verify")
    public ResponseEntity<ManualPayment> verifyPayment(
            @PathVariable Long id,
            @Valid @RequestBody PaymentVerificationRequest request) {
        User admin = getCurrentUserFromContext();
        ManualPayment payment = paymentService.verifyPayment(id, admin, request);
        return ResponseEntity.ok(payment);
    }
    
    @GetMapping("/jobs/pending")
    public ResponseEntity<List<Job>> getPendingJobs() {
        List<Job> jobs = jobService.getPendingJobs();
        return ResponseEntity.ok(jobs);
    }
    
    @PutMapping("/jobs/{id}/approve")
    public ResponseEntity<Job> approveJob(@PathVariable Long id) {
        User admin = getCurrentUserFromContext();
        Job job = jobService.approveJob(id, admin);
        return ResponseEntity.ok(job);
    }
    
    @PutMapping("/jobs/{id}/reject")
    public ResponseEntity<Job> rejectJob(
            @PathVariable Long id,
            @RequestParam String reason) {
        User admin = getCurrentUserFromContext();
        Job job = jobService.rejectJob(id, admin, reason);
        return ResponseEntity.ok(job);
    }
    
    private User getCurrentUserFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

