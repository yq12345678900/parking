package com.parking.common.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class PartnerParam {
    private Integer id;
    private Integer partnerId;
    private Integer paramId;
    private String paramValue;
    private String code;
    private String name;
    private String remark;
    private Date lastValidTime;
}
