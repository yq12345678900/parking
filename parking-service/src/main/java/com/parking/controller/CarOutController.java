package com.parking.controller;

import com.parking.common.api.ApiResponse;
import com.parking.common.cache.ParkLotGateCache;
import com.parking.common.clients.ParkRecordClient;
import com.parking.common.pojo.ParkLotGate;
import com.parking.common.pojo.ParkRecord;
import com.parking.common.pojo.Partner;
import com.parking.common.service.PartnerService;
import com.parking.pojo.CarOutRequest;
import com.parking.pojo.CarOutResponse;
import com.parking.service.CarOutService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/parking")
public class CarOutController {

    @Autowired
    private PartnerService partnerService;

    @Autowired
    private ParkRecordClient parkRecordClient;

    @Autowired
    private CarOutService carOutService;

    @Autowired
    private ParkLotGateCache parkLotGateCache;

    @PostMapping("/car/out")
    public ApiResponse<CarOutResponse> carOut(@RequestBody CarOutRequest request) {
        // 1. 查询停车记录
        // 2. 计算停车费用
        // 3. 更新停车记录状态
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = parkRecordClient.selectParkRecordByOrderId(partner.getId(), request.getParkLotId(), request.getOrderId());
        if (parkRecord != null) {
            carOutService.handleParkRecord(partner, request, parkRecord);
        }
        CarOutResponse carOutResponse = new CarOutResponse();
        carOutResponse.setOrderId(String.valueOf(request.getOrderId()));
        return ApiResponse.success(carOutResponse);
    }

    @PostMapping("/car/out/auto-pay")
    public ApiResponse<CarOutResponse> autoPay(@RequestBody CarOutRequest request) {
        // 处理无感支付
        Partner partner = partnerService.selectByCode("001");
        carOutService.handleUnconsciousPay(request, partner);
        CarOutResponse carOutResponse = new CarOutResponse();
        carOutResponse.setOrderId(String.valueOf(request.getOrderId()));
        return ApiResponse.success(carOutResponse);
    }
}
