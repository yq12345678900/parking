package com.parking.common.pojo;

import lombok.Data;

@Data
public class UnconsciousPayRequest {
    private Integer parkLotId;
    private String inOutType;
    private String bizUuid;
    private String carNumber;
}
