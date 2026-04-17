package com.parking.common.pojo;

import lombok.Data;

import java.util.Date;

@Data
public class Partner {
    private static final long serialVersionUID = -3153287673484702568L;
    private Integer id;
    private String code;
    private String name;
    private Integer type;
    private Integer level;
    private Integer status;
    private String remark;
    private Date createTime;
    private Date updateTime;
    private Integer provinceId;
    private Integer cityId;
    private Integer districtId;
}
