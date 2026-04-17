package com.parking.paymentservice.controller;

import com.parking.common.pojo.ParkLotCcb;
import com.parking.paymentservice.service.ParkLotCcbService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/ParkLotCcb")
public class ParkLotCcbController {

    @Autowired
    private ParkLotCcbService ParkLotCcbService;

    @GetMapping()
    public ParkLotCcb selectParkLotCcb(Integer parkLotId) {
        return ParkLotCcbService.selectOne(parkLotId);
    }

}
