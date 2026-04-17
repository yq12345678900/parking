package com.parking.common.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class MonthlyCarInfo {
    private static final long serialVersionUID = -4415157477982101562L;
    private Integer id;
    private Integer partnerId;
    private Integer parkLotId;
    private String carNumber;
    private Integer carType;
    private Integer status;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String startTime;
    private String endTime;
    private Integer ruleType;
    private String rule;
    private String mobile;
    private String name;
    private Integer userId;
    private Integer paymentAmount;
    private Integer paymentType;
    private LocalDateTime paymentTime;
    private Integer createUserId;
    private LocalDateTime createTime;
    private String remark;
    private Integer cancelUserId;
    private LocalDateTime cancelTime;
    private Integer cancelAmount;
    private LocalDateTime lastValidTime;
    private Integer carPlateColor;
}
