package com.parking.recordservice.service;

import com.parking.common.pojo.ParkRecord;
import org.springframework.stereotype.Service;

@Service
public interface ParkRecordService {

    ParkRecord selectParkRecordByBizUUID(Integer partnerId, String BizUUID, Integer parkLotId);

    boolean saveParkRecord(ParkRecord parkRecord);

    boolean updateParkRecordByBizUUID(ParkRecord parkRecord);
}
