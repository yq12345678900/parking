package com.parking.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.parking.common.dao.MonthlyCarInfoDao;
import com.parking.common.pojo.MonthlyCarInfo;
import com.parking.common.service.MonthlyCarInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MonthlyCarInfoServiceImpl implements MonthlyCarInfoService {

    @Autowired
    private MonthlyCarInfoDao monthlyCarInfoDao;

    @Override
    public MonthlyCarInfo selectOne(MonthlyCarInfo monthlyCarInfo) {

        LambdaQueryWrapper<MonthlyCarInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyCarInfo::getPartnerId, monthlyCarInfo.getPartnerId())
                .eq(MonthlyCarInfo::getParkLotId, monthlyCarInfo.getParkLotId())
                .eq(MonthlyCarInfo::getCarNumber, monthlyCarInfo.getCarNumber())
                .eq(MonthlyCarInfo::getStartDate, monthlyCarInfo.getStartDate())
                .eq(MonthlyCarInfo::getEndDate, monthlyCarInfo.getEndDate())
                .eq(MonthlyCarInfo::getStatus, monthlyCarInfo.getStatus());
        return monthlyCarInfoDao.selectOne(wrapper);
    }

    @Override
    public MonthlyCarInfo selectById(Integer monthlyCarId) {
        LambdaQueryWrapper<MonthlyCarInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MonthlyCarInfo::getPartnerId, monthlyCarId);
        return monthlyCarInfoDao.selectById(wrapper);
    }

    @Override
    public void UpdateMonthlyCarInfo(MonthlyCarInfo monthlyCarInfo) {
        monthlyCarInfoDao.updateById(monthlyCarInfo);
    }
}
