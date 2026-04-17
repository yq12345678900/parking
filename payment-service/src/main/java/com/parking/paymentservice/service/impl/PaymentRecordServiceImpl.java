package com.parking.paymentservice.service.impl;

import com.parking.common.pojo.PaymentRecord;
import com.parking.paymentservice.service.PaymentRecordService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentRecordServiceImpl implements PaymentRecordService {

    @Override
    public PaymentRecord selectByPayment(Integer id, String bizUuid, Integer parkLotId) {
        return null;
    }

    @Override
    public List<PaymentRecord> selectAllByParkUuid(Integer partnerId, String parkUuid, Integer parkLotId) {
        return List.of();
    }

    @Override
    public void savePaymentRecord(PaymentRecord paidRecord) {

    }

    @Override
    public PaymentRecord selectSameRecord(Integer id, Integer parkLotId, String strParkUuid, String strBizUuid, int paymentAmount) {
        return null;
    }

    @Override
    public PaymentRecord selectByUuid(Integer id, String strBizUuid) {
        return null;
    }
}
