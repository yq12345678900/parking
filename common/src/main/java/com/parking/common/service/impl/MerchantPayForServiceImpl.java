package com.parking.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.common.dao.MerchantPayForDao;
import com.parking.common.pojo.MerchantPayFor;
import com.parking.common.service.MerchantPayForService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MerchantPayForServiceImpl implements MerchantPayForService {

    @Autowired
    private MerchantPayForDao merchantPayForDao;

    @Override
    public MerchantPayFor selectByParkRecordIdAndUuid(String bizUuid, Integer id) {
        LambdaQueryWrapper<MerchantPayFor> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(MerchantPayFor::getBizUuid, bizUuid)
                .eq(MerchantPayFor::getParkRecordId, id);
         return merchantPayForDao.selectOne(lambdaQueryWrapper);
    }
}
