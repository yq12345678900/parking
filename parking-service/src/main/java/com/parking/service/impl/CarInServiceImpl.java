package com.parking.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.parking.common.clients.ParkPaymentClient;
import com.parking.common.clients.ParkRecordClient;
import com.parking.common.clients.PayHttpClient;
import com.parking.common.constants.PayConstants;
import com.parking.common.exception.BusinessException;
import com.parking.common.pojo.ParkLotCcb;
import com.parking.common.pojo.ParkRecord;
import com.parking.common.pojo.Partner;
import com.parking.common.pojo.PayBody;
import com.parking.common.service.PartnerService;
import com.parking.common.utils.TimeUtil;
import com.parking.pojo.CarInRequest;
import com.parking.common.pojo.MonthlyCarInfo;
import com.parking.service.CarInService;
import com.parking.common.service.MonthlyCarInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime; 
import com.alibaba.fastjson.JSON;

import ccb.pay.api.util.CCBPayUtil;


@Service
public class CarInServiceImpl implements CarInService {

    @Autowired
    private ParkRecordClient parkRecordClient;

    @Autowired
    private MonthlyCarInfoService monthlyCarInfoService;

    @Autowired
    private ParkPaymentClient parkPaymentClient;

    @Autowired
    private PayHttpClient payHttpClient;

    @Autowired
    private PartnerService partnerService;

    // 添加停车记录
    @Override
    public void addParkRecord(Partner partner, CarInRequest request) {

        Integer parkLotId = request.getParkLotId(); // 停车场id
        String BizUUID = request.getOrderId(); // 唯一标识
        String carNumber = request.getCarNumber(); // 车牌号
        String strDeviceInTime = request.getInTime();
        LocalDateTime deviceInTime = LocalDateTime.parse(strDeviceInTime);// 设备记录的时间
        LocalDateTime systemInTime = TimeUtil.getCurrentTime();// 后端系统当前时间

        //向出入记录表中添加记录
        String strParkType = "1111";
        if(carNumber.length() > 7) strParkType = "1141";
        ParkRecord parkRecord = new ParkRecord();
        parkRecord.setPartnerId(partner.getId());
        parkRecord.setOrgId(2);
        parkRecord.setParkLotId(parkLotId);
        parkRecord.setBerthId(0);
        parkRecord.setBerthNumber("0000");
        parkRecord.setAddBerthNumber("0000");
        parkRecord.setBizUuid(BizUUID);
        parkRecord.setCarNumber(carNumber);
        parkRecord.setCarType(11);
        parkRecord.setMonthlyCarId(GetMonthlyCarID(partner, carNumber, parkLotId));
        parkRecord.setParkTime(systemInTime);
        parkRecord.setParkType(Integer.parseInt(strParkType));
        parkRecord.setParkPartnerUserId(0);
        parkRecord.setParkBatchCode(0);
        parkRecord.setParkBizSn(0);
        parkRecord.setParkParkPotId(parkLotId);
        parkRecord.setLeavTime(LocalDateTime.parse("1900-01-01 00:00:00"));
        parkRecord.setLeavType(0);
        parkRecord.setLeavPartnerUserId(0);
        parkRecord.setLeavBatchCode(0);
        parkRecord.setLeavBizSn(0);
        parkRecord.setLeavParkPotId(parkLotId);
        int iLength = 0;
        parkRecord.setParkingTimeLength((long) iLength);
        parkRecord.setFeeAmount(0);
        parkRecord.setFeeDiscount(0);
        parkRecord.setFeeDiscountType(0);
        parkRecord.setDueAmount(0);
        parkRecord.setPaymentAmount(0);
        parkRecord.setPaymentDiscount(0);
        parkRecord.setDayFeeAmount(0);
        parkRecord.setNightFeeAmount(0);
        parkRecord.setPicCount(0);
        parkRecord.setPosNumber("");
        parkRecord.setArrearStatus(21);
        parkRecord.setArrearAmount(0);
        parkRecord.setSupplyTime(LocalDateTime.parse("1900-01-01 00:00:00"));
        parkRecord.setSupplyAmount(0);
        parkRecord.setSupplyPartnerUserId(0);
        parkRecord.setSupplyBatchCode(0);
        parkRecord.setLeavBizSn(0);
        parkRecord.setUserId(0);
        parkRecord.setCreateTime(LocalDateTime.now());
        parkRecord.setCancleTime(LocalDateTime.parse("1900-01-01 00:00:00"));
        parkRecord.setCancleAmount(0);
        parkRecord.setCanclePartnerUserId(0);
        parkRecord.setRemark("");
        parkRecord.setCarPlateColor(11);
        parkRecord.setLeavUpdateTime(LocalDateTime.parse("1900-01-01 00:00:00"));

        if (parkRecordClient.saveParkRecord(parkRecord)) {
            //建行无感支付的入场处理
            HandleCcbUnconscious(parkLotId,carNumber,BizUUID);
        } else {
            throw new BusinessException("数据保存异常");
        }
    }

    //查询是否包月车，若是则返回包月车ID
    private int GetMonthlyCarID(Partner partner, String carNumber, Integer parkLotId) {

        MonthlyCarInfo monthlyCarInfo = new MonthlyCarInfo();
        monthlyCarInfo.setPartnerId(partner.getId());
        monthlyCarInfo.setParkLotId(parkLotId);
        monthlyCarInfo.setCarNumber(carNumber);
        monthlyCarInfo.setStartDate(TimeUtil.getCurrentTime());
        monthlyCarInfo.setEndDate(TimeUtil.getCurrentTime());
        monthlyCarInfo.setStatus(3);

        MonthlyCarInfo result = monthlyCarInfoService.selectOne(monthlyCarInfo);

        return result == null ? 0 : result.getId();
    }

    //无感支付入场
    private void HandleCcbUnconscious(Integer parkLotId, String carNumber, String BizUUID) {

        ParkLotCcb parkLotCcb = parkPaymentClient.selectParkLotCcb(parkLotId);
        if(null == parkLotCcb) return;
        //需要加密的内容
        StringBuffer tmp = new StringBuffer();
        tmp.append("&TXCODE=");
        tmp.append("WGZF01");	//交易码
        tmp.append("&MERFLAG=");
        tmp.append("1");    //商户类型（1：线上；2：线下）
        tmp.append("&AUTHNO=");
        tmp.append(carNumber);	//车牌号
        //进行加密
        CCBPayUtil ccb = new CCBPayUtil();
        String strParam="";
        try{strParam = ccb.makeCCBParam(tmp.toString(), parkLotCcb.getPosPub());}catch(Exception exc) {};
        //真正提交的内容
        PayBody payBody = new PayBody();
        payBody.setMERCHANTID(PayConstants.strMerID);			//商户号
        payBody.setPOSID(parkLotCcb.getPosId());					//柜台号
        payBody.setBRANCHID(PayConstants.strBranchID);		    //分行号
        payBody.setCcbParam(strParam);						    //加密串
        //提交
        String strReturn = payHttpClient.httpPost(payBody);
        JSONObject jsonReturn = JSON.parseObject(strReturn);

        //Log.info("========无感支付处理，返回码：" + jsonReturn.getString("ERRORCODE").toString() + "&&" + jsonReturn.getString("AUTHSTATUS").toString()  + "======");
        if(!jsonReturn.getString("ERRORCODE").equals("")) return;
        if(!jsonReturn.getString("AUTHSTATUS").equals("1")) return;
        //Log.info("========无感支付处理，车牌号：" + carNumber + "======");
        //写车辆出入数据表
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = new ParkRecord();
        parkRecord.setPartnerId(partner.getId());
        parkRecord.setParkLotId(parkLotId);
        parkRecord.setBizUuid(BizUUID);
        parkRecord.setRemark("unconscious:ccb");
        parkRecordClient.updateParkByBizUuid(parkRecord);
    }
}
