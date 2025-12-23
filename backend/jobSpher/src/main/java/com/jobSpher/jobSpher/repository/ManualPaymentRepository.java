package com.jobSpher.jobSpher.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.jobSpher.jobSpher.model.ManualPayment;
import com.jobSpher.jobSpher.model.User;

@Repository
public interface ManualPaymentRepository extends JpaRepository<ManualPayment, Long> {
    List<ManualPayment> findByEmployer(User employer);
    List<ManualPayment> findByStatus(ManualPayment.PaymentStatus status);
    Optional<ManualPayment> findFirstByEmployerOrderByUploadDateDesc(User employer);
}

