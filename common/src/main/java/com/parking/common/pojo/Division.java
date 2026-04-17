package com.parking.common.pojo;

import lombok.Data;

@Data
public class Division {
    private static final long serialVersionUID = 5470512053628269677L;
    private Integer id;
    private String code;
    private String name;
    private Integer level;
    private Integer parentId;
}
