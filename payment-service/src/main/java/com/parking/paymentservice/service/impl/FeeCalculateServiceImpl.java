package com.parking.paymentservice.service.impl;

import com.parking.paymentservice.service.FeeCalculateService;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class FeeCalculateServiceImpl implements FeeCalculateService {

    @Override
    public int calNew(boolean newEnergyCar, LocalDateTime parkTime, LocalDateTime leaveTime) {
        return 0;
    }

    @Override
    public int calNewHavePayFor(boolean newEnergyCar, LocalDateTime parkTime, LocalDateTime leaveTime, int payForAmount, int payForLength) {
        return 0;
    }
}
