package com.parking.common.service;

import com.parking.common.pojo.ParkRecord;
import com.parking.common.pojo.Partner;

public interface PartnerService {
    Partner selectByCode(String code);

    void selectDataSource(Integer PartnerId);
}
