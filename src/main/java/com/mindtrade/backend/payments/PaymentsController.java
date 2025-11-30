package com.mindtrade.backend.payments;

import com.mindtrade.backend.course.PurchaseRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentsController {

    private final PaymentsService paymentsService;

    @PostMapping("/purchase")
    public ResponseEntity<?> purchase(@RequestBody PurchaseRequest purchaseRequest) {
        return paymentsService.purchase( purchaseRequest);
    }
    @PostMapping("/list")
    public ResponseEntity<?> getPayments(@RequestParam String filter) {
        return paymentsService.getPayments( filter);
    }
    @PostMapping("/changeStatus")
    public ResponseEntity<?> changeStatus(@RequestParam String status, @RequestParam Integer id,@RequestParam(required = false) String reason) {
        return paymentsService.changeStatus( status, id, reason);
    }


}
