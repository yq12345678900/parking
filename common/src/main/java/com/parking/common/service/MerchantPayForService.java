package com.parking.common.service;


import com.parking.common.pojo.MerchantPayFor;

public interface MerchantPayForService {
    MerchantPayFor selectByParkRecordIdAndUuid(String bizUuid, Integer id);
}
