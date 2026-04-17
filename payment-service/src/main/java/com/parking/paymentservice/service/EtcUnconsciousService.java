package com.parking.paymentservice.service;

public interface EtcUnconsciousService {
    void HandleCarOut(Integer parkLotId, String carNumber, String bizUuid);

    void HandleCarIn(Integer parkLotId, String carNumber, String bizUuid);
}
