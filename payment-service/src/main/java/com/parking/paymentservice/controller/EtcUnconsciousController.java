package com.parking.paymentservice.controller;

import com.parking.common.pojo.UnconsciousPayRequest;
import com.parking.paymentservice.service.EtcUnconsciousService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Objects;

//停车场支付（建行无感支付）
//流程：车辆入场判断是否开通无感支付，是的话写入车辆出入场记录；车辆出场时根据车辆出入场记录中的写入值决定是否进行无感支付
@Controller
@RequestMapping("/etc")
public class EtcUnconsciousController {

	@Autowired
	private EtcUnconsciousService etcUnconsciousService;

	@PostMapping("/unconscious-pay")
	public void etcUnconsciousPay(@RequestBody UnconsciousPayRequest unconsciousPayRequest){
		//TODO 无感支付
		String carNumber = unconsciousPayRequest.getCarNumber();
		Integer parkLotId = unconsciousPayRequest.getParkLotId();
		String bizUuid = unconsciousPayRequest.getBizUuid();
		if (Objects.equals(unconsciousPayRequest.getInOutType(), "in")) {
			etcUnconsciousService.HandleCarIn(parkLotId,carNumber,bizUuid);
		} else {
			etcUnconsciousService.HandleCarOut(parkLotId,carNumber,bizUuid);
		}

	}
}
