package com.parking.common.pojo;

import lombok.Data;

@Data
public class Merchant {
    private Integer id;
    private Integer partnerId;
    private String name;
    private String address;
    private Integer provinceId;
    private Integer cityId;
    private Integer districtId;
    private Integer commercialDistrictId;
    private String contactsName;
    private String contactsPhone;
    private String contactsWx;
    private String merchantCode;
    private Integer verified;
    private String remark;
    private Integer moneyAmount;
    private Integer parkLength;
    private String parkLotId;
}
