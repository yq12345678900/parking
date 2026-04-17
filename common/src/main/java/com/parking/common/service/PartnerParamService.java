package com.parking.common.service;

public interface PartnerParamService {

    String selectQRCodePayTimeOut(Integer partnerId);

    String selectQRCodeLeaveTimeOut(Integer partnerId);
}
