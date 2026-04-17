package com.parking.service;

import com.parking.common.pojo.ParkRecord;
import com.parking.common.pojo.Partner;
import com.parking.pojo.CarOutRequest;

public interface CarOutService {
    void handleParkRecord(Partner partner, CarOutRequest carOutRequest, ParkRecord parkRecord);

    void handleUnconsciousPay(CarOutRequest request, Partner partner);
}
