package com.parking.paymentservice.pojo;

import lombok.Data;

@Data
public class PayRequest {
    private Integer parkLotId;
    private String dueAmount;
    private String scanSource;
    private String bizUuid;
    private String repeatToken;
}
