package com.jobSpher.jobSpher.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.jobSpher.jobSpher.dto.PaymentVerificationRequest;
import com.jobSpher.jobSpher.model.Company;
import com.jobSpher.jobSpher.model.ManualPayment;
import com.jobSpher.jobSpher.model.User;
import com.jobSpher.jobSpher.repository.ManualPaymentRepository;

/**
 * Service for manual payment management
 */
@Service
public class PaymentService {
    
    @Autowired
    private ManualPaymentRepository paymentRepository;
    
    @Autowired
    private CompanyService companyService;
    
    @Autowired
    private NotificationService notificationService;
    
    @Transactional
    public ManualPayment uploadPayment(User employer, String filePath, String referenceNumber) {
        ManualPayment payment = new ManualPayment();
        payment.setEmployer(employer);
        payment.setFilePath(filePath);
        payment.setReferenceNumber(referenceNumber);
        payment.setStatus(ManualPayment.PaymentStatus.PENDING);
        
        return paymentRepository.save(payment);
    }
    
    public List<ManualPayment> getPaymentsByEmployer(User employer) {
        return paymentRepository.findByEmployer(employer);
    }
    
    public ManualPayment getLatestPaymentByEmployer(User employer) {
        return paymentRepository.findFirstByEmployerOrderByUploadDateDesc(employer)
                .orElse(null);
    }
    
    public List<ManualPayment> getPendingPayments() {
        return paymentRepository.findByStatus(ManualPayment.PaymentStatus.PENDING);
    }
    
    public ManualPayment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
    
    @Transactional
    public ManualPayment verifyPayment(Long paymentId, User admin, PaymentVerificationRequest request) {
        ManualPayment payment = getPaymentById(paymentId);
        payment.setStatus(request.getStatus());
        payment.setAdminNotes(request.getAdminNotes());
        payment.setVerifiedBy(admin);
        payment.setVerifiedDate(java.time.LocalDateTime.now());
        
        ManualPayment savedPayment = paymentRepository.save(payment);
        
        // Update company payment verified status
        if (request.getStatus() == ManualPayment.PaymentStatus.VERIFIED) {
            Company company = companyService.getCompanyByEmployer(payment.getEmployer());
            companyService.setPaymentVerified(
                company.getId(),
                true
            );
            
            // Notify employer
            notificationService.createNotification(
                payment.getEmployer(),
                "Payment Verified",
                "Your payment proof has been verified. You can now post jobs.",
                "PAYMENT_VERIFIED",
                "/payments/status"
            );
        } else if (request.getStatus() == ManualPayment.PaymentStatus.REJECTED) {
            notificationService.createNotification(
                payment.getEmployer(),
                "Payment Rejected",
                "Your payment proof has been rejected. " + (request.getAdminNotes() != null ? request.getAdminNotes() : ""),
                "PAYMENT_REJECTED",
                "/payments/status"
            );
        }
        
        return savedPayment;
    }
}

