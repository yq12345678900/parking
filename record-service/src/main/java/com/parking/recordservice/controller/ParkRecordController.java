package com.parking.recordservice.controller;

import com.parking.common.api.ApiResponse;
import com.parking.common.pojo.ParkRecord;
import com.parking.common.pojo.Partner;
import com.parking.common.service.PartnerService;
import com.parking.common.utils.TimeUtil;
import com.parking.recordservice.pojo.ParkRecordRequest;
import com.parking.recordservice.service.ParkRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;


@RestController
@RequestMapping("/record")
public class ParkRecordController {

    @Autowired
    ParkRecordService parkRecordService;

    @PostMapping("/park")
    public Boolean saveParkRecord(@RequestBody ParkRecord parkRecord) {
        // TODO 保存停车记录
        return parkRecordService.saveParkRecord(parkRecord);
    }

    @GetMapping("/park")
    public ParkRecord selectParkRecordByBizUUID(Integer partnerId, String BizUUID, Integer parkLotId) {
        // TODO 查询停车记录
        return parkRecordService.selectParkRecordByBizUUID(partnerId, BizUUID, parkLotId);
    }

    @PutMapping("/park")
    public boolean updateParkRecordByBizUUID(@RequestBody ParkRecord parkRecord) {
        // TODO 更新停车记录
        return parkRecordService.updateParkRecordByBizUUID(parkRecord);
    }
}