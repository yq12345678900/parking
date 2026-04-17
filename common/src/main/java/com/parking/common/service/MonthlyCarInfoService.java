package com.parking.common.service;


import com.parking.common.pojo.MonthlyCarInfo;

public interface MonthlyCarInfoService {

    MonthlyCarInfo selectOne(MonthlyCarInfo monthlyCarInfo);

    MonthlyCarInfo selectById(Integer monthlyCarId);

    void UpdateMonthlyCarInfo(MonthlyCarInfo monthlyCarInfo);
}
