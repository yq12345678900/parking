package com.parking.recordservice.pojo;

import lombok.Data;

@Data
public class ParkRecordRequest {
    private String orderId;
    private Integer parkLotId;
    private String carNumber;
    private String inTime;
    private String outTime;
    private Double fee;
}
