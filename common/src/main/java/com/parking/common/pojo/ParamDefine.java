package com.parking.common.pojo;

import lombok.Data;

@Data
public class ParamDefine {
    private Integer id;
    private String code;
    private String name;
    private Integer type;
    private Integer valueType;
    private String remark;
}
