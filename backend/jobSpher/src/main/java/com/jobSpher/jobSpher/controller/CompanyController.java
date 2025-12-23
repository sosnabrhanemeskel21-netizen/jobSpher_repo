package com.jobSpher.jobSpher.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.jobSpher.jobSpher.dto.CompanyRequest;
import com.jobSpher.jobSpher.model.Company;
import com.jobSpher.jobSpher.model.User;
import com.jobSpher.jobSpher.repository.UserRepository;
import com.jobSpher.jobSpher.service.CompanyService;

import jakarta.validation.Valid;

/**
 * Company controller for employer company management
 */
@RestController
@RequestMapping("/api/companies")
@CrossOrigin(origins = "http://localhost:3000")
public class CompanyController {
    
    @Autowired
    private CompanyService companyService;
    
    @Autowired
    private UserRepository userRepository;
    
    @PostMapping
    public ResponseEntity<Company> createCompany(@Valid @RequestBody CompanyRequest request) {
        User employer = getCurrentUserFromContext();
        Company company = companyService.createCompany(employer, request);
        return ResponseEntity.ok(company);
    }
    
    @GetMapping("/my")
    public ResponseEntity<Company> getMyCompany() {
        User employer = getCurrentUserFromContext();
        Company company = companyService.getCompanyByEmployer(employer);
        return ResponseEntity.ok(company);
    }
    
    @PutMapping("/my")
    public ResponseEntity<Company> updateMyCompany(@Valid @RequestBody CompanyRequest request) {
        User employer = getCurrentUserFromContext();
        Company company = companyService.updateCompany(employer, request);
        return ResponseEntity.ok(company);
    }
    
    private User getCurrentUserFromContext() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}

