package com.parking.paymentservice.service;

import com.parking.common.pojo.PaymentRecord;

import java.util.List;

public interface PaymentRecordService {
    PaymentRecord selectByPayment(Integer id, String bizUuid, Integer parkLotId);

    List<PaymentRecord> selectAllByParkUuid(Integer partnerId, String parkUuid, Integer parkLotId);

    void savePaymentRecord(PaymentRecord paidRecord);

    PaymentRecord selectSameRecord(Integer id, Integer parkLotId, String strParkUuid, String strBizUuid, int paymentAmount);

    PaymentRecord selectByUuid(Integer id, String strBizUuid);
}
