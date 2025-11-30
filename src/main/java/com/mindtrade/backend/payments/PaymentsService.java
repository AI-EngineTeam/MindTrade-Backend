package com.mindtrade.backend.payments;

import com.mindtrade.backend.course.PurchaseRequest;
import org.springframework.http.ResponseEntity;

public interface PaymentsService {
    ResponseEntity<?> purchase(PurchaseRequest purchaseRequest);
    ResponseEntity<?> getPayments(String filter);
    ResponseEntity<?> changeStatus(String status, Integer id, String reason);
}
