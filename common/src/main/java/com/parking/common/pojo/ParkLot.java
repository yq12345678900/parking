package com.parking.common.pojo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ParkLot {
    private Integer id;
    private Integer partnerId;
    private String code;
    private String address;
    private String name;
    private Integer type;
    private Integer status;
    private Integer provinceId;
    private Integer cityId;
    private Integer districtId;
    private Integer orgId;
    private Integer orgId1;
    private Integer orgId2;
    private Integer orgId3;
    private Integer orgId4;
    private Integer orgId5;
    private Double longitude;
    private Double latitude;
    private String openTimeBegin;
    private String openTimeEnd;
    private Integer openTimeLength;
    private Integer feeRuleId;
    private Integer berthCount;
    private Integer currentBerthCount;
    private String remark;
    private String feeRuleName;
    private Integer syncStatus;
    private Integer coordShape;
    private String coordValues;
    private Integer detectorCount;
    private Integer detectorOccupyCount;
    private Integer commercialDistrictId;
    private Integer operateType;
    private Integer coordType;
    private Integer freeTime;
    private String timeFreeBegin;
    private String timeFreeEnd;
    private Integer feeMode;
    private LocalDateTime lastValidTime;
    private Integer openType;
    private Integer berthOpenTimeLength;
}
