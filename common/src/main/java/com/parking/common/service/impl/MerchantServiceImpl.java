package com.parking.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import com.parking.common.dao.MerchantDao;
import com.parking.common.pojo.Merchant;
import com.parking.common.service.MerchantService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MerchantServiceImpl implements MerchantService {

    @Autowired
    private MerchantDao merchantDao;

    @Override
    public Merchant selectById(int merchantId) {
        LambdaQueryWrapper<Merchant> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(Merchant::getId, merchantId);
        return merchantDao.selectById(lambdaQueryWrapper);
    }
}
