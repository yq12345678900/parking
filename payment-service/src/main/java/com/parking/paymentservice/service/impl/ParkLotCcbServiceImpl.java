package com.parking.paymentservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.common.pojo.ParkLotCcb;
import com.parking.paymentservice.dao.ParkLotCcbDao;
import com.parking.paymentservice.service.ParkLotCcbService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ParkLotCcbServiceImpl implements ParkLotCcbService {

    @Autowired
    private ParkLotCcbDao ParkLotCcbDao;

    @Override
    public ParkLotCcb selectOne(Integer parkLotId) {
        LambdaQueryWrapper<ParkLotCcb> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ParkLotCcb::getParkLotId, parkLotId);
        return ParkLotCcbDao.selectOne(wrapper);
    }
}
