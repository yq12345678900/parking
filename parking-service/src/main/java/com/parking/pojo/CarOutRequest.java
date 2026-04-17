package com.parking.pojo;

import lombok.Data;

@Data
public class CarOutRequest {
    private Integer orderId;
    private String carNumber;
    private String outTime;
    private Integer parkLotId;
    private String payType;
    private String breaksAmount;
    private String realCharge;
}
