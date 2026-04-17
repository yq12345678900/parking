package com.parking.common.clients;

import com.parking.common.api.ApiResponse;
import com.parking.common.pojo.ParkRecord;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient("record-service")
public interface ParkRecordClient {
    @GetMapping("/park")
    ParkRecord selectParkRecordByBizUUID(@RequestParam("partnerId") Integer partnerId,
                                         @RequestParam("BizUUID") String BizUUID,
                                         @RequestParam("parkLotId") Integer parkLotId);

    @PostMapping("/park")
    boolean saveParkRecord(@RequestBody ParkRecord parkRecord);

    @PutMapping("/park")
    boolean updateParkByBizUuid(@RequestBody ParkRecord parkRecord);

    @GetMapping("/park/order")
    ParkRecord selectParkRecordByOrderId(@RequestParam("partnerId") Integer partnerId,
                                         @RequestParam("parkLotId") Integer parkLotId,
                                         @RequestParam("orderId") Integer orderId);

    @DeleteMapping("/park")
    int deleteRecord(ParkRecord parkRecord);

    @PutMapping("/park/amount")
    int UpdateParkRecord(ParkRecord parkRecord);

    @GetMapping("/park/car-number")
    ParkRecord selectParkRecordByCarNumber(@RequestParam("id") Integer id,
                                           @RequestParam("parkLotId") Integer parkLotId,
                                           @RequestParam("carNumber") String carNumber);
}
