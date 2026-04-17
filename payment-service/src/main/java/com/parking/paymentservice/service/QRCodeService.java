package com.parking.paymentservice.service;

import com.parking.paymentservice.pojo.FeeQueryRequest;
import com.parking.paymentservice.pojo.PayRequest;
import org.springframework.ui.Model;

import javax.servlet.http.HttpSession;
import java.util.Map;

public interface QRCodeService {

    String handleInParkLotPay(Integer parkLotId, Integer parkPotId, String userAgent, Model model);

    String handleOutGate(Integer parkLotId, Integer parkPotId, String userAgent, Model model);

    String handleFeeQuery(FeeQueryRequest feeQueryRequest, Model model);

    Map<String, Object> handlePay(PayRequest payRequest, HttpSession session);

    void handlePayCallback(Map<String, String> params);

    void handleCloudPayCallback(Map<String, String> request);
}
