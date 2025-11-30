package com.mindtrade.backend.course;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PurchaseRequest {

    private String accountNumber;
    private String trnxId;
    private String sourceId;
    private String sourceType;
    private String discountCode;


}
