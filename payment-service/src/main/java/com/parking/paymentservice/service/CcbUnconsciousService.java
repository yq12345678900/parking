package com.parking.paymentservice.service;

public interface CcbUnconsciousService {
    void handleCarOut(Integer parkLotId, String carNumber, String bizUuid);

    void handleCarIn(Integer parkLotId, String carNumber, String bizUuid);
}
