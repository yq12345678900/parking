package com.parking.paymentservice.service.impl;

import ccb.pay.api.util.CCBPayUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.parking.common.clients.ParkPaymentClient;
import com.parking.common.clients.ParkRecordClient;
import com.parking.common.clients.PayHttpClient;
import com.parking.common.constants.ParkRecordConstant;
import com.parking.common.constants.ParkingConstant;
import com.parking.common.constants.PayConstants;
import com.parking.common.constants.PaymentRecordConstant;
import com.parking.common.pojo.*;
import com.parking.common.service.MerchantPayForService;
import com.parking.common.service.MerchantService;
import com.parking.common.service.MonthlyCarInfoService;
import com.parking.common.service.PartnerService;
import com.parking.common.utils.TimeUtil;
import com.parking.common.pojo.PaymentRecord;
import com.parking.paymentservice.service.CcbUnconsciousService;
import com.parking.paymentservice.service.FeeCalculateService;
import com.parking.paymentservice.service.PaymentRecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class CcbUnconsciousServiceImpl implements CcbUnconsciousService {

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

    @Autowired
    private PayHttpClient payHttpClient;

    @Autowired
    private ParkPaymentClient parkPaymentClient;

    public void handleCarIn(Integer parkLotId, String carNumber, String bizUuid)
    {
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
        JSONObject jsonReturn = JSONObject.parseObject(strReturn);
        //log.info("========无感支付处理，返回码：" + jsonReturn.getString("ERRORCODE").toString() + "&&" + jsonReturn.getString("AUTHSTATUS").toString()  + "======");
        if(!jsonReturn.getString("ERRORCODE").equals("")) return;
        if(!jsonReturn.getString("AUTHSTATUS").equals("1")) return;
        //log.info("========无感支付处理，车牌号：" + carNumber + "======");
        //写车辆出入数据表
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = new ParkRecord();
        parkRecord.setPartnerId(partner.getId());
        parkRecord.setParkLotId(parkLotId);
        parkRecord.setBizUuid(bizUuid);
        parkRecord.setRemark("unconscious:ccb");
        parkRecordClient.updateParkByBizUuid(parkRecord);
    }

    public void handleCarOut(Integer parkLotId, String carNumber, String bizUuid)
    {
        //查询车辆出入记录，获取当前车辆是否支持无感支付
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partner.getId(), bizUuid, parkLotId);
        if(!parkRecord.getRemark().equals("unconscious:ccb")) return;
        if (parkRecord.getMonthlyCarId() > 0) return;
        int orgId = parkRecord.getOrgId();
        int parkpotId = parkRecord.getParkParkPotId();
        MerchantPayFor merchantPayFor = merchantPayForService.selectByParkRecordIdAndUuid(parkRecord.getBizUuid(), parkRecord.getId());
        if(merchantPayFor == null)
        {
            //判断15分钟内有没有缴费，有的话直接放行
            PaymentRecord paymentRecord = paymentRecordService.selectByPayment(partner.getId(), parkRecord.getBizUuid(), parkLotId);
            if(null != paymentRecord)
            {
                int paidAmount = paymentRecord.getPaymentAmount();
                LocalDateTime fromTime = paymentRecord.getPaymentTime();
                long disSecond = calcSecondsDis(fromTime, TimeUtil.getCurrentTime());
                boolean bPaidComplete = PaidComplete(partner.getId(),parkRecord.getBizUuid(),parkLotId);
                if((paidAmount > 0) && (disSecond < 900)&&(bPaidComplete))
                {
                    //boolean bSendPayInfoToTerminal = SendPayInfoToTerminal(parkLotId,bizUuid,carNumber,Integer.toString(paidAmount/100));
                    //if (!bSendPayInfoToTerminal) log.info("[" + TimeUtil.getCurrentTime() +"]下发线上缴费信息到停车场未成功！原因未知！");
                    return;
                }
            }
        }
        //确定出场时间，默认为是当前时间
        LocalDateTime leaveTime = TimeUtil.getCurrentTime();
        try
        {
            if(!parkRecord.getLeavTime().equals(LocalDateTime.of(1970, 1, 1, 0, 0, 0)))
            {
                //若记录的有出场时间且距当前大于15分钟，认为该记录不是本次的（本次入场未能正确识别，故该记录是上次的），此时需要管理员判断
                long tmpSecond = calcSecondsDis(parkRecord.getLeavTime(),leaveTime);
                if(tmpSecond > 900)
                {
                    log.info("[" + TimeUtil.getCurrentTime() + "]车辆（"+carNumber +"）已出场，上次出场时间：" + parkRecord.getLeavTime());
                    return;
                }
                //若记录的有出场时间且距当前小于15分钟，认为是场内扫码出场，因为扫码支付完成后会将当时的时间认为是出场时间
                leaveTime = parkRecord.getLeavTime();
                /*本逻辑有一个问题：若场内扫码，但超过了15分钟再出场怎么办？*/
            }
        }
        catch(Exception Exc)
        {
            log.info(Exc.toString());
            return;
        }
        //是否新能源车
        boolean newEnergyCar = parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_NEV;
        //需要支付的总金额（有可能有部分已经支付：已支付但未在规定时间内出场）
        int feeAmount = 0;
        //可折扣的费用
        int disAmount = 0;
        //商户代付的金额
        int payForAmount = 0;
        //正常情况下应付的金额
        feeAmount = feeCalculateService.calNew(newEnergyCar,parkRecord.getParkTime(), leaveTime);
        //代付情况下应付的金额
        if((merchantPayFor != null) &&(merchantPayFor.getPayForAmount()>0))
        {
            int merchantId = merchantPayFor.getMerchantId();
            Merchant merchant = merchantService.selectById(merchantId);
            int payForLength = merchant.getParkLength();
            payForAmount = merchantPayFor.getPayForAmount();
            int feeAmountHavePayFor = feeCalculateService.calNewHavePayFor(newEnergyCar,parkRecord.getParkTime(), leaveTime,payForAmount,payForLength) + payForAmount;
            disAmount = feeAmount -  feeAmountHavePayFor;
            feeAmount = feeAmountHavePayFor;
        }
        //是否特殊车辆（特殊车辆免费）
        if (parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_SPECIAL) disAmount = feeAmount;
        //写出入记录中的计费总额，折扣金额和应付金额（在出入记录中，应付金额不考虑已支付的，只是计费金额减去折扣金额）
        boolean bUpdateParkRecord = UpdateParkRecord(partner.getId(),parkRecord.getBizUuid(),feeAmount,disAmount,feeAmount-disAmount,parkLotId);
        if (!bUpdateParkRecord) System.out.println("[" + TimeUtil.getCurrentTime() + "]更新出入记录数据表（计费金额、折扣金额和应付金额）未成功！交易号：" + parkRecord.getBizUuid());
        //查询有没有已支付部分车费
        int paidAmount = GetPaidAmountByParkUuid(parkRecord.getPartnerId(),parkRecord.getBizUuid(),parkLotId);
        //实际应付的金额
        int dueAmount = feeAmount - disAmount -paidAmount;
        //若处于免费状态则直接返回（因现场也有配置费率，免费可自动开闸，此处无需再处理）
        if (dueAmount == 0)
        {
            //新能源车要特殊处理，主要是狄耐克的收费系统不支持东台的新能源车费率模式，此处特意写为5元，以方便出场
            //if(newEnergyCar) SendPayInfoToTerminal(parkRecord.getParklotId(),parkRecord.getBizUuid(),carNumber,"5");
            return;
        }
        //转无感支付（无感支付的交易号跟车辆出场号一致）
        String strPosNumber = String.valueOf(parkRecord.getPosNumber());
        boolean bPayResult = doPay(parkLotId,bizUuid,carNumber,dueAmount/100);
        if (!bPayResult) log.info("[" + TimeUtil.getCurrentTime() + "]无感支付（金额：" + dueAmount +  "）未成功！交易号：" + parkRecord.getBizUuid());
        else
        {
            //写数据库支付表
            boolean bInsertPaymentRecord = InsertPaymentRecord(partner.getId(),orgId,parkLotId,parkpotId,bizUuid,carNumber,"43",dueAmount,0,bizUuid);
            if (!bInsertPaymentRecord) log.info("[" + TimeUtil.getCurrentTime() + "]插入支付记录数据表未成功！原因未知！");
            //写数据库出入记录表
            bUpdateParkRecord = UpdateParkRecord(partner.getId(),bizUuid,dueAmount,parkLotId);
            if (!bUpdateParkRecord) log.info("[" + TimeUtil.getCurrentTime() + "]更新出入记录数据表未成功！原因未知！");
            //新能源车为了保持和岗亭系统一致，此处在paymentAmount加上1元
            if(newEnergyCar) dueAmount += 100;
            //线上缴费信息下发到道闸系统
            boolean bSendPayInfoToTerminal = SendPayInfoToTerminal(parkLotId,carNumber,Integer.toString(dueAmount/100) + ".00","43",bizUuid,strPosNumber);
            if (!bSendPayInfoToTerminal) log.info("[" + TimeUtil.getCurrentTime() +"]下发线上缴费信息到停车场未成功！原因未知！");
        }
    }

    private long calcSecondsDis(LocalDateTime parkTime, LocalDateTime outTime) {
        long disTime = outTime.toEpochSecond(ZoneOffset.of("+8")) - parkTime.toEpochSecond(ZoneOffset.of("+8"));
        long s = (disTime / 1000);
        return s;
    }

    //判断有没有支付所有的费用
    private boolean PaidComplete(int partnerId,String bizUuid,Integer parkLotId)
    {
        boolean result = true;

        ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partnerId, bizUuid, parkLotId);
        int dueAmount = parkRecord.getDueAmount();
        int paidAmount = parkRecord.getPaymentAmount();
        int paidDiscount = parkRecord.getPaymentDiscount();
        if(dueAmount>(paidAmount+paidDiscount)) result = false;

        return result;
    }

    //向停车场下发线上支付成功信息
    private boolean SendPayInfoToTerminal(Integer parkLotId,String carNumber,String payAmount,String payMode,String bizUuid,String strParkBizSn)
    {
        boolean bResult = true;
        try
        {
            //发送请求的字符串
            Map<String,Object> map=new HashMap<>();
            map.put("service","send_payresult");
            map.put("parklot_id",parkLotId);
            map.put("car_number",carNumber);
            map.put("price",payAmount);
            map.put("order_id",bizUuid);
            map.put("parking_serial",strParkBizSn);
            map.put("pay_mode",payMode);
            String strOut= JSON.toJSONString(map);

            //创建客户端Socket，指定服务器地址和端口
            try
            {
                InetAddress addr = InetAddress.getByName("192.168.37.11");
                Socket clientSocket = new Socket();
                try
                {
                    clientSocket.connect(new InetSocketAddress(addr, 8969), 3000);
                    clientSocket.setSoTimeout(3000);
                    if (clientSocket.isConnected())
                    {
                        PrintWriter pw = new PrintWriter(clientSocket.getOutputStream());
                        pw.println(strOut + "\n");
                        pw.flush();
                        //需要确定是否添加下面这一句
                        clientSocket.shutdownOutput();
                    }
                    bResult = true;
                }
                catch (Exception e)
                {
                    System.out.println(e.getMessage());
                }
                finally
                {
                    clientSocket.close();
                    clientSocket = null;
                }
            }
            catch(Exception e) {};

        }
        catch(Exception Exc)
        {
            log.info("[" + TimeUtil.getCurrentTime() + "]向停车场下发线上支付结果失败:"+Exc.toString());
            bResult = false;
        }
        return bResult;
    }

    //更新出入记录中的计费金额、折扣金额、应付金额
    private boolean UpdateParkRecord(int partnerId,String bizUuid,int feeAmount,int disAmount,int dueAmount,Integer parkLotId)
    {
        try
        {
            ParkRecord parkRecord = new ParkRecord();
            parkRecord.setPartnerId(partnerId);
            parkRecord.setParkLotId(parkLotId);
            parkRecord.setBizUuid(bizUuid);
            parkRecord.setFeeAmount(feeAmount);
            parkRecord.setFeeDiscount(disAmount);
            parkRecord.setDueAmount(dueAmount);
            parkRecordClient.updateParkByBizUuid(parkRecord);
        }
        catch(Exception Exc)
        {
            return false;
        }
        return true;
    }

    //更新出入记录中的已支付信息
    private boolean UpdateParkRecord(int partnerId,String bizUuid,int payment,Integer parkLotId)
    {
        try
        {
            ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partnerId, bizUuid, parkLotId);
            int paidAmount = parkRecord.getPaymentAmount();
            payment +=paidAmount;
//            String leavTime = df.format(parkRecord.getLeavTime());
            //封闭式停车场无支付折扣
            ParkRecord newParkRecord = new ParkRecord();
//	        if(leavTime.equals("1900-01-01 00:00:00"))
//	        {
//	        	Date timeLeav = new Date();
//	        	long tParkLength = calcSecondsDis(parkRecord.getParkTime(),timeLeav);
//	        	newParkRecord.setLeavTime(timeLeav);
//	        	newParkRecord.setParkingTimeLength(tParkLength);
//	        }
            newParkRecord.setPartnerId(partnerId);
            newParkRecord.setParkLotId(parkLotId);
            newParkRecord.setBizUuid(bizUuid);
            newParkRecord.setPaymentDiscount(0);
            newParkRecord.setPaymentAmount(payment);
            newParkRecord.setArrearStatus(ParkRecordConstant.ARREAR_STATUS_COMPLETE);
            parkRecordClient.updateParkByBizUuid(newParkRecord);
        }
        catch(Exception Exc)
        {
            return false;
        }
        return true;
    }

    //插入新的支付记录
    private boolean InsertPaymentRecord(int partnerId,int orgId,int parkLotId,int parkpotId,String bizUuid,String carNumber,String payMode,int payAmount,int disAmount,String parkUuid)
    {
        PaymentRecord paidRecord = new PaymentRecord();
        paidRecord.setPartnerId(partnerId);
        paidRecord.setOrgId(orgId);
        paidRecord.setParkLotId(parkLotId);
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
        paidRecord.setPaymentTime(TimeUtil.getCurrentTime());
        paidRecord.setPaymentAmount(payAmount);
        paidRecord.setPaymentDiscount(disAmount);
        //支付方式要进行处理，比如32是微信补缴，此处要变为31，而微信补缴的32在pay_mode_ext中体现
        String strPayMode = payMode.substring(0,1) + "1";
        paidRecord.setPaymodeId(Integer.parseInt(strPayMode));
        paidRecord.setPaymentType(PaymentRecordConstant.PAYMENT_TYPE_PAYMENT);
        paidRecord.setPaymentSourceInfo("");
        paidRecord.setPaymentSourceNum(parkUuid);
        paidRecord.setPaymentStatus(PaymentRecordConstant.PAYMENT_STATUS_COMPLETED);
        paidRecord.setInsertTime(TimeUtil.getCurrentTime());
        paidRecord.setHandleStatus(PaymentRecordConstant.HANDLE_STATUS_UNHANDLE);
        paidRecord.setHandleTime(LocalDateTime.of(1970, 1, 1, 0, 0, 0));
        paidRecord.setHandleMessage("");
        paidRecord.setRemark("");
        paidRecord.setPaymentExtData("");
        paidRecord.setPayModeExt(payMode);
        paidRecord.setCarPlateColor(0);
        try
        {
            paymentRecordService.savePaymentRecord(paidRecord);
        }
        catch(Exception Exc)
        {
            return false;
        }
        return true;
    }

    //根据车辆出入号获得已支付的金额
    private int GetPaidAmountByParkUuid(Integer partnerId,String parkUuid,Integer parkLotId)
    {
        int iPaidAmount = 0;
        List<PaymentRecord> lstPaymentRecord = paymentRecordService.selectAllByParkUuid(partnerId, parkUuid, parkLotId);
        if(null == lstPaymentRecord) return iPaidAmount;
        for (int i=0;i<lstPaymentRecord.size();i++)
        {
            PaymentRecord paidRecord = lstPaymentRecord.get(i);
            iPaidAmount  += paidRecord.getPaymentAmount();
        }
        return iPaidAmount;
    }

    //正式无感支付扣款
    private boolean doPay(Integer parkLotId, String bizUuid, String carNumber, int iFeeAmount)
    {
        ParkLotCcb parkLotCcb = parkPaymentClient.selectParkLotCcb(parkLotId);
        if(null == parkLotCcb)  return false;
        //需要加密的内容
        StringBuffer tmp = new StringBuffer();
        tmp.append("&TXCODE=");
        tmp.append("WGZF00");									//交易码
        tmp.append("&MERFLAG=");
        tmp.append("1");											//商户类型（1：线上；2：线下）
        tmp.append("&ORDERID=");
        tmp.append(bizUuid);									//交易码
        tmp.append("&AUTHNO=");
        tmp.append(carNumber);							//车牌号
        tmp.append("&AMOUNT=");
        tmp.append(iFeeAmount);								//支付的金额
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
        JSONObject jsonReturn = JSONObject.parseObject(strReturn);
        if(jsonReturn.getString("ERRORCODE").equals("12")) return false;
        if(!jsonReturn.getString("RESULT").equals("Y")) return false;
        return true;
    }
}
