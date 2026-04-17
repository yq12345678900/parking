package com.parking.controller;

import com.parking.common.api.ApiResponse;
import com.parking.common.clients.ParkRecordClient;
import com.parking.common.pojo.ParkRecord;
import com.parking.common.pojo.Partner;
import com.parking.common.service.PartnerService;
import com.parking.common.utils.TimeUtil;
import com.parking.pojo.CarInRequest;
import com.parking.pojo.CarInResponse;
import com.parking.pojo.CarOutResponse;
import com.parking.service.CarInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;


@RestController
@RequestMapping("/parking")
public class CarInController {

    @Autowired
    PartnerService partnerService;

    @Autowired
    ParkRecordClient parkRecordClient;

    @Autowired
    CarInService carInService;

    @PostMapping("/car/in")
    public ApiResponse<CarInResponse> carIn(@RequestBody CarInRequest request) {
        // TODO 1. 判断是否在场
        // TODO 2. 创建订单
        // TODO 3. Redis 记录在场车辆

        // 查询代码为001的合伙人
        Partner partner = partnerService.selectByCode("001");
        // 通过合伙人的id，设备唯一标识id和停车场id查询停车记录（feign调用）
        ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partner.getId(), request.getOrderId(), request.getParkLotId());
        // 添加停车记录
        if (parkRecord == null) {
            carInService.addParkRecord(partner, request);
        }
        CarInResponse carInResponse = new CarInResponse();
        carInResponse.setOrderId(String.valueOf(request.getOrderId()));
        return ApiResponse.success(carInResponse);
    }
}
