package com.parking.common.clients;

import com.parking.common.pojo.ParkLotCcb;
import com.parking.common.pojo.UnconsciousPayRequest;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient("payment-service")
public interface ParkPaymentClient {
    @GetMapping("/ParkLotCcb")
    ParkLotCcb selectParkLotCcb (int parkLotId);

    @PostMapping("/ccb/unconscious-pay")
    void ccbUnconsciousPay(@RequestBody UnconsciousPayRequest unconsciousPayRequest);

    @PostMapping("/etc/unconscious-pay")
    void etcUnconsciousPay(@RequestBody UnconsciousPayRequest unconsciousPayRequest);
}
