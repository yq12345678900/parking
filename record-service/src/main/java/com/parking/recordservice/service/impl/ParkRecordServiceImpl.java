package com.parking.recordservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.common.pojo.ParkRecord;
import com.parking.common.service.PartnerService;
import com.parking.recordservice.dao.ParkRecordDao;
import com.parking.recordservice.service.ParkRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ParkRecordServiceImpl implements ParkRecordService {

    @Autowired
    private ParkRecordDao parkRecordDao;

    @Autowired
    private PartnerService partnerService;

    @Override
    public ParkRecord selectParkRecordByBizUUID(Integer partnerId, String BizUUID, Integer parkLotId) {
        // 判断partner数据是否完善，设置数据源
        partnerService.selectDataSource(partnerId);

        LambdaQueryWrapper<ParkRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ParkRecord::getParkLotId, parkLotId)
                .eq(ParkRecord::getPartnerId, partnerId)
                .eq(ParkRecord::getBizUuid, Integer.valueOf(BizUUID));
        return parkRecordDao.selectOne(lambdaQueryWrapper);
    }

    // 插入停车记录
    @Override
    public boolean saveParkRecord(ParkRecord parkRecord) {
        return parkRecordDao.insert(parkRecord) > 0;
    }

    @Override
    public boolean updateParkRecordByBizUUID(ParkRecord parkRecord) {
        LambdaQueryWrapper<ParkRecord> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(ParkRecord::getBizUuid, parkRecord.getBizUuid());
        return parkRecordDao.update(parkRecord, lambdaQueryWrapper) > 0;
    }
}
