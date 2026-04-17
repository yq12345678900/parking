package com.parking.common.pojo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;

@Data
public class ParkRecord {
    private static final long serialVersionUID = -1608577221213103018L;
    private Integer id;
    private Integer partnerId;
    private Integer orgId;
    private Integer parkLotId;
    private Integer berthId;
    private String berthNumber;
    private String addBerthNumber;
    private String bizUuid;
    private String carNumber;
    private Integer carType;
    private Integer monthlyCarId;
    private LocalDateTime parkTime;
    private Integer parkType;
    private Integer parkPartnerUserId;
    private Integer parkBatchCode;
    private Integer parkBizSn;
    private Integer parkParkPotId;
    private LocalDateTime leavTime;
    private Integer leavType;
    private Integer leavPartnerUserId;
    private Integer leavBatchCode;
    private Integer leavBizSn;
    private Integer leavParkPotId;
    private Long parkingTimeLength;
    private Integer feeAmount;
    private Integer feeDiscount;
    private Integer feeDiscountType;
    private Integer dueAmount;
    private Integer paymentDiscount;
    private Integer paymentAmount;
    private Integer dayFeeAmount;
    private Integer nightFeeAmount;
    private Integer picCount;
    private String posNumber;
    private Integer arrearStatus;
    private Integer arrearAmount;
    private LocalDateTime supplyTime;
    private Integer supplyAmount;
    private Integer supplyPartnerUserId;
    private Integer supplyBatchCode;
    private Integer supplyBizSn;
    private Integer userId;
    private LocalDateTime createTime;
    private LocalDateTime cancleTime;
    private Integer canclePartnerUserId;
    private Integer cancleAmount;
    private String remark;
    private Integer carPlateColor;
    private LocalDateTime leavUpdateTime;
    private Integer analysisCount;
    private Integer analysisOccupyCount;
    private double analysisRate;
}
