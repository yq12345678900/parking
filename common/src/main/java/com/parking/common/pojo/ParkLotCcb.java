package com.parking.common.pojo;

import lombok.Data;

@Data
public class ParkLotCcb {
    private Integer id;
    private Integer partnerId;
    private Integer parkLotId;
    private String posId;
    private String posPub;
    private String remark;
}
