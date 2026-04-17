package com.parking.paymentservice.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.parking.common.clients.ParkRecordClient;
import com.parking.common.constants.ParkRecordConstant;
import com.parking.common.constants.ParkingConstant;
import com.parking.common.constants.PayConstants;
import com.parking.common.constants.PaymentRecordConstant;
import com.parking.common.pojo.*;
import com.parking.common.service.MerchantPayForService;
import com.parking.common.service.MerchantService;
import com.parking.common.service.MonthlyCarInfoService;
import com.parking.common.service.PartnerService;
import com.parking.common.utils.PayMD5;
import com.parking.common.utils.TimeUtil;
import com.parking.common.pojo.PaymentRecord;
import com.parking.paymentservice.service.EtcUnconsciousService;
import com.parking.paymentservice.service.FeeCalculateService;
import com.parking.paymentservice.service.PaymentRecordService;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.HttpResponse;
import org.apache.http.HttpStatus;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.util.EntityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Slf4j
@Service
public class EtcUnconsciousServiceImpl implements EtcUnconsciousService {

    @Autowired
    private PartnerService partnerService;

    @Autowired
    private ParkRecordClient parkRecordClient;

    @Autowired
    private MerchantPayForService merchantPayForService;

    @Autowired
    private PaymentRecordService paymentRecordService;

    @Autowired
    private MonthlyCarInfoService monthlyCarInfoService;

    @Autowired
    private FeeCalculateService feeCalculateService;

    @Autowired
    private MerchantService merchantService;

    @Override
    public void HandleCarOut(Integer parkLotId, String carNumber, String bizUuid) {
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partner.getId(), bizUuid, parkLotId);
        if (parkRecord.getMonthlyCarId() > 0) return;
        LocalDateTime leaveTime = TimeUtil.getCurrentTime();
        try {
            //判断有没有已完全缴费，有的话直接放行
            PaymentRecord paymentRecord = paymentRecordService.selectByPayment(partner.getId(), parkRecord.getBizUuid(), parkLotId);
            if (null != paymentRecord) {
                int paidAmount = paymentRecord.getPaymentAmount();
                LocalDateTime fromTime = paymentRecord.getPaymentTime();
                long disSecond = calcSecondsDis(fromTime, leaveTime);
                boolean bPaidComplete = PaidComplete(partner.getId(), parkRecord.getBizUuid(), parkLotId);
                if ((paidAmount > 0) && (disSecond < 900) && (bPaidComplete)) return;
            }
            //Log.info("[" + df.format(new Date()) + "]Etc测试02");
            //确定出场时间，默认为是当前时间
            LocalDateTime currentTime = TimeUtil.getCurrentTime();
            long tmpSecond = 0;
            if (!parkRecord.getLeavTime().equals(currentTime)) {
                //若记录的有出场时间且距当前大于15分钟，认为该记录不是本次的（本次入场未能正确识别，故该记录是上次的），此时需要管理员判断
                tmpSecond = calcSecondsDis(parkRecord.getLeavTime(), leaveTime);
                if (tmpSecond > 900) {
                    log.info("[" + currentTime + "]车辆（" + carNumber + "）已出场，上次出场时间：" + parkRecord.getLeavTime());
                    return;
                }
                //若记录有出场时间且距当前小于15分钟，认为是场内扫码出场，因为扫码支付完成后会将当时的时间认为是出场时间
                leaveTime = parkRecord.getLeavTime();
            }
            //Log.info("[" + df.format(new Date()) + "]Etc测试03");
            //是否新能源车
            boolean newEnergyCar = parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_NEV;
            //需要支付的总金额（有可能有部分已经支付：已支付但未在规定时间内出场）
            int feeAmount = 0;
            //可折扣的费用
            int disAmount = 0;
            //商户代付的金额
            int payForAmount = 0;
            //包月车的特殊处理
            if (parkRecord.getMonthlyCarId() > 0) parkRecord.setParkTime(GetMonthlyCarParkTime(parkRecord));
            //正常情况下应付的金额
            feeAmount = feeCalculateService.calNew(newEnergyCar, parkRecord.getParkTime(), leaveTime);
            //代付情况下应付的金额
            MerchantPayFor merchantPayFor = merchantPayForService.selectByParkRecordIdAndUuid(parkRecord.getBizUuid(), parkRecord.getId());
            if ((merchantPayFor != null) && (merchantPayFor.getPayForAmount() > 0)) {
                int merchantId = merchantPayFor.getMerchantId();
                Merchant merchant = merchantService.selectById(merchantId);
                int payForLength = merchant.getParkLength();
                payForAmount = merchantPayFor.getPayForAmount();
                int feeAmountHavePayFor = feeCalculateService.calNewHavePayFor(newEnergyCar, parkRecord.getParkTime(), leaveTime, payForAmount, payForLength) + payForAmount;
                disAmount = feeAmount - feeAmountHavePayFor;
                feeAmount = feeAmountHavePayFor;
            }
            //Log.info("[" + df.format(new Date()) + "]Etc测试04");
            //是否特殊车辆（特殊车辆免费）
            if (parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_SPECIAL)
                disAmount = feeAmount;

            //写出入记录中的计费总额，折扣金额和应付金额（在出入记录中，应付金额不考虑已支付的，只是计费金额减去折扣金额）
            boolean bUpdateParkRecord = UpdateParkRecord(partner.getId(), parkRecord.getBizUuid(), feeAmount, disAmount, feeAmount - disAmount, parkLotId);
            if (!bUpdateParkRecord)
                System.out.println("[" + TimeUtil.getCurrentTime() + "]更新出入记录数据表（计费金额、折扣金额和应付金额）未成功！交易号：" + parkRecord.getBizUuid());
            //查询有没有已支付部分车费
            int paidAmount = GetPaidAmountByParkUuid(parkRecord.getPartnerId(), parkRecord.getBizUuid(), parkLotId);
            //实际应付的金额
            int dueAmount = feeAmount - disAmount - paidAmount;
            //int dueAmount = 1;
            //若处于免费状态则直接返回（因现场也有配置费率，免费可自动开闸，此处无需再处理）
            if (dueAmount == 0) return;
            //Log.info("[" + df.format(new Date()) + "]Etc测试05");
            //转无感支付（无感支付的交易号跟车辆出场号一致）
            boolean bPayResult = doPay(parkLotId, bizUuid, carNumber, dueAmount, tmpSecond, parkRecord.getParkTime(), TimeUtil.getCurrentTime());
            if (!bPayResult)
                log.info("[" + TimeUtil.getCurrentTime() + "]ETC支付（金额：" + dueAmount + "）未成功！交易号：" + parkRecord.getBizUuid());
            //Log.info("[" + df.format(new Date()) + "]Etc测试09");
        } catch (Exception Exc) {
            log.info(Exc.toString());
            return;
        }
    }

    @Override
    public void HandleCarIn(Integer parkLotId, String carNumber, String bizUuid) {

    }

    private long calcSecondsDis(LocalDateTime parkTime, LocalDateTime outTime) {
        long disTime = outTime.toEpochSecond(ZoneOffset.of("+8")) - parkTime.toEpochSecond(ZoneOffset.of("+8"));
        long s = (disTime / 1000);
        return s;
    }

    //判断有没有支付所有的费用
    private boolean PaidComplete(int partnerId, String bizUuid, Integer parkLotId) {
        boolean result = true;

        ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partnerId, bizUuid, parkLotId);
        int dueAmount = parkRecord.getDueAmount();
        int paidAmount = parkRecord.getPaymentAmount();
        int paidDiscount = parkRecord.getPaymentDiscount();
        if (dueAmount > (paidAmount + paidDiscount)) result = false;

        return result;
    }

    //包月车的进场时间
    private LocalDateTime GetMonthlyCarParkTime(ParkRecord parkRecord) {

        LocalDateTime parkTime = parkRecord.getParkTime();

        MonthlyCarInfo monthlyCarInfo = monthlyCarInfoService.selectById(parkRecord.getMonthlyCarId());
        LocalDateTime endDate = monthlyCarInfo.getEndDate();
        if (endDate.isAfter(parkRecord.getParkTime()) && endDate.isBefore(TimeUtil.getCurrentTime())) {
            parkTime = monthlyCarInfo.getEndDate().plusDays(1);
        }

        return parkTime;
    }

    //更新出入记录中的计费金额、折扣金额、应付金额
    private boolean UpdateParkRecord(int partnerId, String bizUuid, int feeAmount, int disAmount, int dueAmount, Integer parkLotId) {
        try {
            ParkRecord parkRecord = new ParkRecord();
            parkRecord.setPartnerId(partnerId);
            parkRecord.setParkLotId(parkLotId);
            parkRecord.setBizUuid(bizUuid);
            parkRecord.setFeeAmount(feeAmount);
            parkRecord.setFeeDiscount(disAmount);
            parkRecord.setDueAmount(dueAmount);
            parkRecordClient.updateParkByBizUuid(parkRecord);
        } catch (Exception Exc) {
            return false;
        }
        return true;
    }

    //根据车辆出入号获得已支付的金额
    private int GetPaidAmountByParkUuid(Integer partnerId, String parkUuid, Integer parkLotId) {
        int iPaidAmount = 0;
        List<PaymentRecord> lstPaymentRecord = paymentRecordService.selectAllByParkUuid(partnerId, parkUuid, parkLotId);
        if (null == lstPaymentRecord) return iPaidAmount;
        for (int i = 0; i < lstPaymentRecord.size(); i++) {
            PaymentRecord paidRecord = lstPaymentRecord.get(i);
            iPaidAmount += paidRecord.getPaymentAmount();
        }
        return iPaidAmount;
    }

    //正式无感支付扣款(万集)
    private boolean doPay(Integer parkLotId, String bizUuid, String carNumber, int iFeeAmount, long tmpSecond, LocalDateTime entryTime, LocalDateTime orderPostTime) {
        //主体请求数据
        JSONObject objBody = new JSONObject();
        String strTs = String.valueOf(System.currentTimeMillis() / 1000);
        objBody.put("laneId", "080");
        objBody.put("sType", "9001");
        objBody.put("tType", "0");
        objBody.put("paySerialNo", String.format("%04d", parkLotId) + bizUuid);
        objBody.put("transAmount", iFeeAmount);
        objBody.put("vehplateColor", "0");
        objBody.put("vehplateNo", carNumber);
        objBody.put("parkTime", dateDiff(entryTime, orderPostTime, "yyyyMMddHHmmss"));
        objBody.put("enterTime", entryTime);
        objBody.put("leaveTime", orderPostTime);
        objBody.put("exitOrderNo", String.format("%04d", parkLotId) + bizUuid);
        //Log.info("[" + df.format(new Date()) + "]" + objBody.toJSONString());

        //消息内容
        JSONObject objMain = new JSONObject();
        objMain.put("cmd", "ETC");
        objMain.put("integratorId", "13207607782341");
        objMain.put("lotCode", "41ffddf08ba64d2bba628b3fb0d69f19");
        objMain.put("ts", strTs);
        objMain.put("auth", PayMD5.md5Str("ETC264420927307845267972958232645" + strTs + "d39a553f318e4b338afef6ed8c36b323").toLowerCase());
        objMain.put("data", objBody);
        //Log.info("[" + df.format(new Date()) + "]"+JSONObject.toJSONString(objMain));

        //提交
        JSONObject jsonReturn = doPost(PayConstants.strEtcUnconsciousPayUrl, objMain);
        //Log.info("[" + df.format(new Date()) + "]" + jsonReturn.toJSONString());
        if (!jsonReturn.getString("rCode").equals("0000")) return false;
        //Log.info("[" + df.format(new Date()) + "]Etc测试08");
        payresult(jsonReturn);

        return true;
    }

    private String dateDiff(LocalDateTime startTime, LocalDateTime endTime, String format) {
        String strReturn = "";

        SimpleDateFormat sd = new SimpleDateFormat(format);
        //一天的毫秒数
        long nd = 1000 * 24 * 60 * 60;
        //一小时的毫秒数
        long nh = 1000 * 60 * 60;
        //一分钟的毫秒数
        long nm = 1000 * 60;
        //一秒钟的毫秒数
        long ns = 1000;
        long diff;
        long day = 0;
        long hour = 0;
        long min = 0;
        long second = 0;
        //获得两个时间的毫秒时间差异
        diff = endTime.toEpochSecond(ZoneOffset.of("+8")) - startTime.toEpochSecond(ZoneOffset.of("+8"));
        //计算差多少天
        day = diff / nd;
        //计算差多少小时
        hour = diff / nh - day * 24 * 60;
        //计算差多少分钟
        min = diff / nm - day * 24 * 60 - hour * 60;
        //计算差多少秒
        second = diff / ns - day * 24 * 60 * 60 - hour * 60 * 60 - min * 60;
        //输出结果
        strReturn = day + "天" + hour + "小时" + min + "分" + second + "秒";

        return strReturn;
    }

    private JSONObject doPost(String url, JSONObject jsonObject) {
        JSONObject result = null;
        CloseableHttpClient httpclient = HttpClientBuilder.create().build();
        HttpPost httpPost = new HttpPost(url);
        httpPost.setHeader("Content-Type", "application/json;charset=utf-8");
        RequestConfig requestConfig = RequestConfig.custom().setConnectionRequestTimeout(5000).setSocketTimeout(5000).setConnectTimeout(5000).build();
        httpPost.setConfig(requestConfig);
        try {
            httpPost.setEntity(new StringEntity(JSONObject.toJSONString(jsonObject), "utf-8"));
            HttpResponse response = httpclient.execute(httpPost);
            int statusCode = response.getStatusLine().getStatusCode();
            if (HttpStatus.SC_OK == statusCode) {
                //如果响应码是 200
                result = JSONObject.parseObject(EntityUtils.toString(response.getEntity()));
            }
        } catch (IOException e) {
            System.out.print("【Error】:" + e.getMessage());
        }
        return result;
    }


    //向停车场下发线上支付成功信息
    private boolean SendPayInfoToTerminal(String parklotId, String carNumber, String payAmount, String payMode, String strBizUuid, String strParkBizSn) {
        boolean bResult = true;
        try {
            //发送请求的字符串
            Map<String, Object> map = new HashMap<>();
            map.put("service", "send_payresult");
            map.put("parklot_id", parklotId);
            map.put("car_number", carNumber);
            map.put("price", payAmount);
            map.put("order_id", strBizUuid);
            map.put("parking_serial", strParkBizSn);
            map.put("pay_mode", payMode);
            String strOut = JSON.toJSONString(map);

            //创建客户端Socket，指定服务器地址和端口
            try {
                InetAddress addr = InetAddress.getByName("192.168.37.11");
                Socket clientSocket = new Socket();
                try {
                    clientSocket.connect(new InetSocketAddress(addr, 8969), 3000);
                    clientSocket.setSoTimeout(3000);
                    if (clientSocket.isConnected()) {
                        PrintWriter pw = new PrintWriter(clientSocket.getOutputStream());
                        pw.println(strOut + "\n");
                        pw.flush();
                        //需要确定是否添加下面这一句
                        clientSocket.shutdownOutput();
                    }
                    bResult = true;
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                } finally {
                    clientSocket.close();
                    clientSocket = null;
                }
            } catch (Exception e) {
            }
            ;

        } catch (Exception Exc) {
            log.info("[" + TimeUtil.getCurrentTime() + "]向停车场下发线上支付结果失败:" + Exc.toString());
            bResult = false;
        }
        return bResult;
    }

    //插入新的支付记录
    private boolean InsertPaymentRecord(int partnerId, int orgId, int parklotId, int parkpotId, String bizUuid, String carNumber, String payMode, int payAmount, int disAmount, String parkUuid) {
        LocalDateTime nowTime = TimeUtil.getCurrentTime();
        PaymentRecord paidRecord = new PaymentRecord();
        paidRecord.setPartnerId(partnerId);
        paidRecord.setOrgId(orgId);
        paidRecord.setParkLotId(parklotId);
        paidRecord.setParkpotId(parkpotId);
        paidRecord.setPartnerUserId(0);
        paidRecord.setBizUuid(bizUuid);
        paidRecord.setBerthId(0);
        paidRecord.setUserId(0);
        paidRecord.setCarNumber(carNumber);
        paidRecord.setBatchCode(0);
        paidRecord.setBizSn(0);
        paidRecord.setFromAccountId(0);
        paidRecord.setToAccountId(0);
        paidRecord.setPaymentTime(nowTime);
        paidRecord.setPaymentAmount(payAmount);
        paidRecord.setPaymentDiscount(disAmount);
        //支付方式要进行处理，比如32是微信补缴，此处要变为31，而微信补缴的32在pay_mode_ext中体现
        String strPayMode = payMode.substring(0, 1) + "1";
        paidRecord.setPaymodeId(Integer.parseInt(strPayMode));
        paidRecord.setPaymentType(PaymentRecordConstant.PAYMENT_TYPE_PAYMENT);
        paidRecord.setPaymentSourceInfo("");
        paidRecord.setPaymentSourceNum(parkUuid);
        paidRecord.setPaymentStatus(PaymentRecordConstant.PAYMENT_STATUS_COMPLETED);
        paidRecord.setInsertTime(nowTime);
        paidRecord.setHandleStatus(PaymentRecordConstant.HANDLE_STATUS_UNHANDLE);
        paidRecord.setHandleTime(LocalDateTime.of(1970, 1, 1, 0, 0, 0));
        paidRecord.setHandleMessage("");
        paidRecord.setRemark("");
        paidRecord.setPaymentExtData("");
        paidRecord.setPayModeExt(payMode);
        paidRecord.setCarPlateColor(0);
        try {
            paymentRecordService.savePaymentRecord(paidRecord);
        } catch (Exception Exc) {
            return false;
        }
        return true;
    }

    //交易结果反馈页面(万集)
    private void payresult(JSONObject jsonReturn) {
        //Log.info("[" + df.format(new Date()) + "]Etc返回01");
        try {
            //Log.info("[" + df.format(new Date()) + "]Etc返回011【" + jsonReturn.toJSONString() + "】");
            //支付方式
            String scanSource = PaymentRecordConstant.EXT_PAYMODE_ETC;
            //支付的金额
            String strPayment = jsonReturn.getString("transAmount");
            int paymentAmount = Integer.parseInt(strPayment);
            //车辆出入的uuid
            String strRemark2 = jsonReturn.getString("paySerialNo");
            String strParklotId = strRemark2.substring(0, 4);
            int iTmp = Integer.parseInt(strParklotId);
            strParklotId = String.valueOf(iTmp);
            String strParkUuid = strRemark2.substring(4, strRemark2.length());
            //Log.info("[" + df.format(new Date()) + "]Etc返回03");
            //交易号，每扫一次新生成一个
            String[] idd = UUID.randomUUID().toString().split("-");
            String strBizUuid = idd[0] + idd[1] + idd[4];
            Partner partner = partnerService.selectByCode("001");
            ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partner.getId(), strParkUuid, Integer.valueOf(strParklotId));
            int orgId = parkRecord.getOrgId();
            int parklotId = parkRecord.getParkLotId();
            int parkpotId = parkRecord.getParkParkPotId();
            String strPosNumber = String.valueOf(parkRecord.getPosNumber());
            String carNumber = parkRecord.getCarNumber();
            //Log.info("[" + df.format(new Date()) + "]Etc返回04");
            //PaymentRecord paymentRecord = paymentRecordRouterService.routerGetByPaymentSourceNum(partner.getId(),strParkUuid,strParklotId);
            //if (null == paymentRecord)
            //{
            //线上缴费信息下发到道闸系统
            //新能源车为了保持和岗亭系统一致，此处在paymentAmount加上1元
            boolean newEnergyCar = parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_NEV;
            if (newEnergyCar) paymentAmount += 100;
            boolean bSendPayInfoToTerminal = SendPayInfoToTerminal(String.valueOf(parklotId), carNumber, String.valueOf(paymentAmount / 100).toString(), scanSource, strParkUuid, strPosNumber);
            if (!bSendPayInfoToTerminal)
                log.info("[" + TimeUtil.getCurrentTime() + "]下发线上缴费信息到停车场未成功！原因未知！");
            if (newEnergyCar) paymentAmount -= 100;
            //写数据库支付表
            boolean bInsertPaymentRecord = InsertPaymentRecord(partner.getId(), orgId, parklotId, parkpotId, strBizUuid, carNumber, scanSource, paymentAmount, 0, strParkUuid);
            if (!bInsertPaymentRecord)
                log.info("[" + TimeUtil.getCurrentTime() + "]插入支付记录数据表未成功！原因未知！");
            //log.info("[" + TimeUtil.getCurrentTime() + "]Etc返回06");
            //写数据库出入记录表
            boolean bUpdateParkRecord = UpdateParkRecord(partner.getId(), strParkUuid, paymentAmount, scanSource, parklotId);
            if (!bUpdateParkRecord) log.info("[" + TimeUtil.getCurrentTime() + "]更新出入记录数据表未成功！原因未知！");
            //log.info("[" + TimeUtil.getCurrentTime() + "]Etc返回07");
            if (!bInsertPaymentRecord || (!bUpdateParkRecord)) return;
            if (!PaidComplete(partner.getId(), strParkUuid, parklotId)) return;
            //}
        } catch (Exception exc) {
            log.info(exc.toString());
        }
         //Log.info("[" + df.format(new Date()) + "]Etc返回02");
    }

    //更新出入记录中的已支付信息
    private boolean UpdateParkRecord(int partnerId,String bizUuid,int payment,String scanSource, Integer parkLotId)
    {
        try
        {
            //已有记录
            ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partnerId, bizUuid, parkLotId);
            int dueAmount = parkRecord.getDueAmount();
            int paidAmount = parkRecord.getPaymentAmount();
            int paidDiscount = parkRecord.getPaymentDiscount();
//            String leavTime = df.format(parkRecord.getLeavTime());
            //更新的内容
            ParkRecord newParkRecord = new ParkRecord();
            newParkRecord.setPartnerId(partnerId);
            newParkRecord.setParkLotId(parkLotId);
            newParkRecord.setBizUuid(bizUuid);
            payment +=paidAmount;
            newParkRecord.setPaymentAmount(payment);
//	        if(leavTime.equals("1900-01-01 00:00:00"))
//	        {
//	        	Date timeLeav = new Date();
//	        	long tParkLength = calcSecondsDis(parkRecord.getParkTime(),timeLeav);
//	        	newParkRecord.setLeavTime(timeLeav);
//	        	newParkRecord.setParkingTimeLength(tParkLength);
//	        }
            if(dueAmount>(payment+paidDiscount))
            {
                //已支付的金额+支付折扣<应支付的金额，则状态依然为支付未完成
                newParkRecord.setArrearAmount(dueAmount-payment-paidDiscount);
                newParkRecord.setArrearStatus(ParkRecordConstant.ARREAR_STATUS_UNCOMPLETE);
            }
            else
            {
                newParkRecord.setArrearAmount(0);
                newParkRecord.setArrearStatus(ParkRecordConstant.ARREAR_STATUS_COMPLETE);
            }
            parkRecordClient.updateParkByBizUuid(newParkRecord);
        }
        catch(Exception Exc)
        {
            return false;
        }
        return true;
    }
}
