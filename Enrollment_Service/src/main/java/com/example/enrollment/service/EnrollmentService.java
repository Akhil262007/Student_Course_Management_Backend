
package com.example.enrollment.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.enrollment.client.CourseClient;
import com.example.enrollment.client.PaymentClient;
import com.example.enrollment.dto.CourseResponse;
import com.example.enrollment.dto.PaymentRequest;
import com.example.enrollment.dto.PaymentResponse;
import com.example.enrollment.entity.Enrollment;
import com.example.enrollment.repository.EnrollmentRepository;

@Service
public class EnrollmentService {

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private CourseClient courseClient;

    @Autowired
    private PaymentClient paymentClient;

    public Enrollment createEnrollment(
            Enrollment enrollment,
            String authorizationHeader) {

        // Verify that the course exists
        CourseResponse course = courseClient.getCourseById(
                enrollment.getCourseId(), authorizationHeader);

        if (course == null) {
            throw new RuntimeException("Course not found");
        }

        enrollment.setStatus("PENDING");
        enrollment.setEnrollmentDate(LocalDateTime.now());

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);

        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setEnrollmentId(savedEnrollment.getId());
        paymentRequest.setStudentId(savedEnrollment.getStudentId());
        paymentRequest.setAmount(5000.0);
        paymentRequest.setStatus("SUCCESS");
        paymentRequest.setPaymentDate(LocalDateTime.now());

        try {
            PaymentResponse paymentResponse =
                    paymentClient.makePayment(paymentRequest);

            if (paymentResponse == null) {
                savedEnrollment.setStatus("PAYMENT_FAILED");
                enrollmentRepository.saveAndFlush(savedEnrollment);
                throw new RuntimeException("Payment response is empty");
            }

            if ("SUCCESS".equalsIgnoreCase(paymentResponse.getStatus())) {
                savedEnrollment.setStatus("CONFIRMED");
            } else {
                savedEnrollment.setStatus("PAYMENT_FAILED");
                enrollmentRepository.saveAndFlush(savedEnrollment);
                throw new RuntimeException("Payment failed");
            }

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            savedEnrollment.setStatus("PAYMENT_FAILED");
            enrollmentRepository.saveAndFlush(savedEnrollment);
            throw new RuntimeException("Payment service error", e);
        }

        return enrollmentRepository.save(savedEnrollment);
    }

    public List<Enrollment> getAllEnrollments() {
        return enrollmentRepository.findAll();
    }

    public Enrollment getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Enrollment not found with ID: " + id));
    }

    public Enrollment updateEnrollmentStatus(Long id, String status) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollment.setStatus(status);
        return enrollmentRepository.save(enrollment);
    }

    public void deleteEnrollment(Long id) {
        Enrollment enrollment = getEnrollmentById(id);
        enrollmentRepository.delete(enrollment);
    }
}
