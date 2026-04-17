package com.parking.paymentservice.controller;

import com.parking.paymentservice.pojo.FeeQueryRequest;
import com.parking.paymentservice.pojo.PayRequest;
import com.parking.paymentservice.service.QRCodeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.Map;

@Controller
@RequestMapping(("/qr-code-pay"))
public class QRCodeController {

    @Autowired
    private QRCodeService qrCodeService;

    @GetMapping("/in-park-lot")
    public String inParkLotPay(Integer parkLotId, Integer parkPotId, @RequestHeader("User-Agent") String userAgent, Model model) {
        return qrCodeService.handleInParkLotPay(parkLotId, parkPotId, userAgent, model);
    }

    @GetMapping("/out-gate")
    public String outGatePay(Integer parkLotId, Integer parkPotId, @RequestHeader("User-Agent") String userAgent, Model model) {
        return qrCodeService.handleOutGate(parkLotId, parkPotId, userAgent, model);
    }

    @PostMapping("/fee-query")
    public String feeQuery(@RequestBody FeeQueryRequest feeQueryRequest, Model model) {
        return qrCodeService.handleFeeQuery(feeQueryRequest, model);
    }

    @PostMapping("/pay")
    public Map<String, Object> pay(@RequestBody PayRequest payRequest, HttpSession session) {
        return qrCodeService.handlePay(payRequest, session);
    }

    @GetMapping("/pay-callback")
    public void payCallback(@RequestParam Map<String, String> params) {
        qrCodeService.handlePayCallback(params);
    }

    @GetMapping("/h5-pay-success")
    public String h5PaySuccess(@RequestParam Map<String, String> request) {
        String strResult = request.get("SUCCESS");
        if (!strResult.equals("Y")) return "errorUnknown";
        //哪种扫描方式
        String scanSource = request.get("REMARK1");
        //包月支付（H5方式）
        if (scanSource.equals("22")) return "paySuccessMonthly";

        return "paySuccess";
    }

    @GetMapping("/cloud-pay-callback")
    public void cloudPayResult(@RequestParam Map<String, String> request) {
        qrCodeService.handleCloudPayCallback(request);
    }
}
