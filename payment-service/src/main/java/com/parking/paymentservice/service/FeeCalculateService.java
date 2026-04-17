package com.parking.paymentservice.service;

import java.time.LocalDateTime;

public interface FeeCalculateService {
    int calNew(boolean newEnergyCar, LocalDateTime parkTime, LocalDateTime leaveTime);

    int calNewHavePayFor(boolean newEnergyCar, LocalDateTime parkTime, LocalDateTime leaveTime, int payForAmount, int payForLength);
}
