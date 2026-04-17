package com.parking.common.pojo;

import lombok.Data;

import java.time.LocalDateTime;


@Data
public class PaymentRecord {
    private Integer id;
    private Integer partnerId;
    private Integer orgId;
    private Integer parkLotId;
    private Integer parkpotId;
    private Integer partnerUserId;
    private String bizUuid;
    private Integer berthId;
    private Integer userId;
    private String carNumber;
    private Integer carPlateColor;
    private Integer batchCode;
    private Integer bizSn;
    private Integer fromAccountId;
    private Integer toAccountId;
    private LocalDateTime paymentTime;
    private Integer paymentAmount;
    private Integer paymentDiscount;
    private Integer paymodeId;
    private Integer paymentType;
    private String paymentSourceInfo;
    private String paymentSourceNum;
    private Integer paymentStatus;
    private LocalDateTime insertTime;
    private Integer handleStatus;
    private LocalDateTime handleTime;
    private String remark;
    private String paymentExtData;
    private Integer settleStatus;
    private String handleMessage;
    private String payModeExt;
    private Integer payChannel;
}
