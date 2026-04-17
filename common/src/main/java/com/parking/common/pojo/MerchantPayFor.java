package com.parking.common.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MerchantPayFor {
    private Integer id;
    private Integer partnerId;
    private Integer merchantId;
    private Integer parkLotId;
    private Integer parkRecordId;
    private String bizUuid;
    private String payForType;
    private Integer payForAmount;
    private String remark;
    private LocalDateTime payForTime;
}
