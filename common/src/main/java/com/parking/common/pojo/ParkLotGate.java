package com.parking.common.pojo;

import lombok.Data;

@Data
public class ParkLotGate {
    private Integer id;
    private Integer partnerId;
    private Integer parkLotId;
    private Integer gateId;
    private String remark;
}
