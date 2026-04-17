package com.parking.paymentservice.pojo;

import lombok.Data;

@Data
public class FeeQueryRequest {
    private Integer parkLotId;
    private Integer parkPotId;
    private String scanSource;
    private String carNumber;
}


