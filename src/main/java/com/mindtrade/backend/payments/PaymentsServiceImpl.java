package com.mindtrade.backend.payments;

import com.mindtrade.backend.course.PurchaseRequest;
import com.mindtrade.backend.database.DbExecutionService;
import com.mindtrade.backend.subscriptions.SubscriptionService;
import com.mindtrade.backend.user.UserService;
import com.mindtrade.backend.utils.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentsServiceImpl implements PaymentsService{

    private final UserService userService;
    private final DbExecutionService dbService;
    private final JdbcTemplate jdbcTemplate;
    private final SubscriptionService subscriptionService;


    @Override
    public ResponseEntity<?> purchase(PurchaseRequest purchaseRequest) {
        Map<String, Object> param = new LinkedHashMap<>();
        param.put("contentType", purchaseRequest.getSourceType());
        param.put("contentId", purchaseRequest.getSourceId());
        param.put("userId", userService.currentUserId());
        param.put("couponCode", purchaseRequest.getDiscountCode());
        param.put("paymentMethod", "bKash");
        param.put("accountNumber", purchaseRequest.getAccountNumber());
        param.put("trnxId", purchaseRequest.getTrnxId());
        dbService.executeFunction("fn_purchase", param);
        return Utils.success("Purchased Successfully", null);
    }

    @Override
    public ResponseEntity<?> getPayments(String filter) {
        String sql = "SELECT \n" +
                "pInfo.id as 'id', " +
                "DATE_FORMAT(pInfo.created_at, '%H:%i %p - %d %M %Y') AS 'date', \n" +
                "pInfo.content_type AS 'contentType',\n" +
                "IF(pInfo.content_type = 'course', \n" +
                "\t(select title from course where id = pInfo.content_id ),\n" +
                "\t(select title from question_bank where id = pInfo.content_id )\n" +
                ") AS 'itemName', \n" +
                "CONCAT(u.first_name, ' ', u.last_name) AS 'userName', \n" +
                "pInfo.payment_method AS 'paymentMethod', \n" +
                "pInfo.account_number AS 'accountNumber', \n" +
                "pInfo.transaction_id AS 'trnxId', \n" +
                "pInfo.payable_amount AS 'payableAmount'\n" +
                "FROM payment_info pInfo\n" +
                "INNER JOIN users u ON u.id = pInfo.user_id\n" +
                "WHERE payment_status = ? ";
        return ResponseEntity.ok(jdbcTemplate.queryForList(sql, filter));
    }

    @Override
    public ResponseEntity<?> changeStatus(String status, Integer id, String reason) {
        Map<String, Object> param = new LinkedHashMap<>();
        param.put("paymentId", id);
        param.put("paymentStatus", status);
        param.put("inReason", reason);
        param.put("userId", userService.currentUserId());
        Object payerId = dbService.executeFunction("fn_approve_payment", param);
        subscriptionService.send(Integer.parseInt(payerId.toString()), "Your order has been "+ status);
        return Utils.success("Updated",null);
    }
}
