package com.parking.service;

import com.parking.common.pojo.Partner;
import com.parking.pojo.CarInRequest;

public interface CarInService {
    void addParkRecord(Partner partner, CarInRequest carInRequest);
}
