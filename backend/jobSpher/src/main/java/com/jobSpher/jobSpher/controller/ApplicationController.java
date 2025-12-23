package com.jobSpher.jobSpher.controller;

import com.jobSpher.jobSpher.dto.ApplicationRequest;
import com.jobSpher.jobSpher.dto.ApplicationStatusUpdateRequest;
import com.jobSpher.jobSpher.model.Application;
import com.jobSpher.jobSpher.model.Job;
import com.jobSpher.jobSpher.model.User;
import com.jobSpher.jobSpher.repository.UserRepository;
import com.jobSpher.jobSpher.service.ApplicationService;
import com.jobSpher.jobSpher.service.FileStorageService;
import com.jobSpher.jobSpher.service.JobService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * Application controller for job applications
 */
@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "http://localhost:3000")
public class ApplicationController {
    
    @Autowired
    private ApplicationService applicationService;
    
    @Autowired
    private FileStorageService fileStorageService;
    
    @Autowired
    private JobService jobService;
    
    @Autowired
    private UserRepository userRepository;
    
    private static final String[] ALLOWED_RESUME_TYPES = {"application/pdf", "application/msword", 
                                                          "application/vnd.openxmlformats-officedocument.wordprocessingml.document"};
    
    @PostMapping
    public ResponseEntity<Application> createApplication(
            @RequestParam("jobId") Long jobId,
            @RequestParam(value = "resume", required = false) MultipartFile resume,
            @RequestParam(value = "coverLetter", required = false) String coverLetter) {
        
        User jobSeeker = getCurrentUserFromContext();
        
        // Get resume path - either from upload or user's existing resume
        String resumePath;
        if (resume != null && !resume.isEmpty()) {
            if (!fileStorageService.isValidFileType(resume, ALLOWED_RESUME_TYPES)) {
                throw new RuntimeException("Invalid resume file type. Only PDF and DOC/DOCX are allowed.");
            }
            try {
                resumePath = fileStorageService.storeFile(resume, "resumes");
            } catch (java.io.IOException e) {
                throw new RuntimeException("Failed to store resume: " + e.getMessage());
            }
        } else {
            // Use user's existing resume if available
            resumePath = jobSeeker.getResumePath();
            if (resumePath == null) {
                throw new RuntimeException("Resume is required");
            }
        }
        
        ApplicationRequest request = new ApplicationRequest();
        request.setJobId(jobId);
        request.setCoverLetter(coverLetter);
        
        Application application = applicationService.createApplication(jobSeeker, request, resumePath);
        return ResponseEntity.ok(application);
    }
    
    @GetMapping("/my")
    public ResponseEntity<List<Application>> getMyApplications() {
        User jobSeeker = getCurrentUserFromContext();
        List<Application> applications = applicationService.getApplicationsByJobSeeker(jobSeeker);
        return ResponseEntity.ok(applications);
    }
    
    @GetMapping("/job/{jobId}")
    public ResponseEntity<List<Application>> getApplicationsByJob(@PathVariable Long jobId) {
        User employer = getCurrentUserFromContext();
        Job job = jobService.getJobById(jobId);
        
        // Verify employer owns the job
        if (!job.getCompany().getEmployer().getId().equals(employer.getId())) {
            throw new RuntimeException("Unauthorized");
        }
        
        List<Application> applications = applicationService.getApplicationsByJob(job);
        return ResponseEntity.ok(applications);
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<Application> updateApplicationStatus(
            @PathVariable Long id,
            @Valid @RequestBody ApplicationStatusUpdateRequest request) {
        User employer = getCurrentUserFromContext();
        Application application = applicationService.updateApplicationStatus(id, employer, request);
        return ResponseEntity.ok(application);
    }
    
    private User getCurrentUserFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

