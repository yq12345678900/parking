package com.parking.paymentservice.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.common.cache.ParkLotCache;
import com.parking.common.cache.ParkLotGateCache;
import com.parking.common.cache.PaymentRecordCache;
import com.parking.common.clients.CloudPayHttpClient;
import com.parking.common.clients.ParkRecordClient;
import com.parking.common.clients.PayHttpClient;
import com.parking.common.constants.ParkRecordConstant;
import com.parking.common.constants.ParkingConstant;
import com.parking.common.constants.PayConstants;
import com.parking.common.constants.PaymentRecordConstant;
import com.parking.common.dao.ParkLotDao;
import com.parking.common.pojo.*;
import com.parking.common.service.*;
import com.parking.common.utils.PayMD5;
import com.parking.common.utils.TimeUtil;
import com.parking.paymentservice.pojo.FeeQueryRequest;
import com.parking.paymentservice.pojo.PayQrUrl;
import com.parking.paymentservice.pojo.PayRequest;
import com.parking.common.pojo.PaymentRecord;
import com.parking.paymentservice.service.FeeCalculateService;
import com.parking.paymentservice.service.ParkLotCcbService;
import com.parking.paymentservice.service.PaymentRecordService;
import com.parking.paymentservice.service.QRCodeService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import javax.servlet.http.HttpSession;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URLDecoder;
import java.security.*;
import java.security.cert.X509Certificate;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.*;

@Slf4j
@Service
public class QRCodeServiceImpl implements QRCodeService {

    @Autowired
    private ParkLotGateCache parkLotGateCache;

    @Autowired
    private ParkLotCache parkLotCache;

    @Autowired
    private ParkLotDao parkLotDao;

    @Autowired
    private PartnerService partnerService;

    @Autowired
    private ParkRecordClient parkRecordClient;

    @Autowired
    private MerchantPayForService merchantPayForService;

    @Autowired
    private PaymentRecordService paymentRecordService;

    @Autowired
    private FeeCalculateService feeCalculateService;

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private PartnerParamService partnerParamService;

    @Autowired
    private MonthlyCarInfoService monthlyCarInfoService;

    @Autowired
    private ParkLotCcbService parkLotCcbService;

    @Autowired
    private PayHttpClient payHttpClient;

    @Autowired
    private PaymentRecordCache paymentRecordCache;

    @Override
    public String handleInParkLotPay(Integer parkLotId, Integer parkPotId, String userAgent, Model model) {
        String agent = userAgent.toLowerCase();
        if ((StringUtils.indexOf(agent, "micromessenger") < 0) && (StringUtils.indexOf(agent, "alipayclient") < 0) && (StringUtils.indexOf(agent, "ccbloongpay") < 0) && (StringUtils.indexOf(agent, "cloudpay") < 0)) {
            log.info("[" + TimeUtil.getCurrentTime() + "]非微信/支付宝/龙支付/银联进行的扫码，扫描来源（" + agent + "）");
            return "errorScanType";
        }
        //根据扫码方式确定支付的方式
        String scanSource = PaymentRecordConstant.EXT_PAYMODE_OTHER;                                                                                        //默认为不识别的支付方式
        if (StringUtils.indexOf(agent, "micromessenger") > 0)
            scanSource = PaymentRecordConstant.EXT_PAYMODE_WECHAT;                //支付方式为微信
        if (StringUtils.indexOf(agent, "alipayclient") > 0)
            scanSource = PaymentRecordConstant.EXT_PAYMODE_ALIPAY;                            //支付方式为支付宝
        if (StringUtils.indexOf(agent, "ccbwebview") > 0)
            scanSource = PaymentRecordConstant.EXT_PAYMODE_CCB;                                //支付方式为龙支付
        if (StringUtils.indexOf(agent, "cloudpay") > 0) scanSource = PaymentRecordConstant.EXT_PAYMODE_UNIONPAY;
        //支付方式为银联
        //返回停车费查询入口页面（车牌号输入页面）
        model.addAttribute("parkLotId", "34");
        model.addAttribute("parkPotId", "34");
        model.addAttribute("scanSource", scanSource);

        return "index";
    }

    @Override
    public String handleOutGate(Integer parkLotId, Integer parkPotId, String userAgent, Model model) {
        String agent = userAgent.toLowerCase();
        if ((StringUtils.indexOf(agent, "micromessenger") < 0) && (StringUtils.indexOf(agent, "alipayclient") < 0) && (StringUtils.indexOf(agent, "ccbloongpay") < 0) && (StringUtils.indexOf(agent, "cloudpay") < 0)) {
            log.info("[" + TimeUtil.getCurrentTime() + "]非微信/支付宝/龙支付/银联进行的扫码，扫描来源（" + agent + "）");
            return "errorScanType";
        }

        //根据扫码方式确定支付的方式
        String scanSource = PaymentRecordConstant.EXT_PAYMODE_OTHER;                                                                                        //默认为不识别的支付方式
        if (StringUtils.indexOf(agent, "micromessenger") > 0)
            scanSource = PaymentRecordConstant.EXT_PAYMODE_WECHAT;                //支付方式为微信
        if (StringUtils.indexOf(agent, "alipayclient") > 0)
            scanSource = PaymentRecordConstant.EXT_PAYMODE_ALIPAY;                            //支付方式为支付宝
        if (StringUtils.indexOf(agent, "ccbwebview") > 0)
            scanSource = PaymentRecordConstant.EXT_PAYMODE_CCB;                                //支付方式为龙支付
        if (StringUtils.indexOf(agent, "cloudpay") > 0) scanSource = PaymentRecordConstant.EXT_PAYMODE_UNIONPAY;
        //支付方式为银联
        //返回停车费查询入口页面（车牌号输入页面）
        model.addAttribute("parkLotId", "34");
        model.addAttribute("parkPotId", "34");
        model.addAttribute("scanSource", scanSource);

        //----------开始：针对出口直付（无需输入车牌号）--------------
        String carNumber = GetOutGateCarNumber(38);
        if ("".equals(carNumber)) return "index";

        //在缓存中查询
        ParkLot parkLot = parkLotCache.getParkLot(parkLotId);
        // 判断缓存中是否存在，如不存在则在数据库中查询再存入缓存中
        if (parkLot == null) {
            LambdaQueryWrapper<ParkLot> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(ParkLot::getId, parkLotId);
            parkLot = parkLotDao.selectOne(queryWrapper);
            parkLotCache.saveParkLot(parkLot);
        }
        String parkLotName = parkLot.getName();


        //查找最近的入场记录
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = parkRecordClient.selectParkRecordByCarNumber(partner.getId(), parkLotId, carNumber);
        if (null == parkRecord) {
            log.info("[" + TimeUtil.getCurrentTime() + "]未找到车辆（" + carNumber + "）入场记录!");
            return "noParkingPay";
        }
        //确定出场时间，默认为是当前时间
        LocalDateTime leaveTime = TimeUtil.getCurrentTime();
        try {
            //若记录有出场时间且距当前大于15分钟，认为该记录不是本次的（本次入场未能正确识别，故该记录是上次的），此时需要管理员判断
            long tmpSecond = calcSecondsDis(parkRecord.getLeavTime(), leaveTime);
            if (tmpSecond > 900) {
                log.info("[" + TimeUtil.getCurrentTime() + "]车辆（" + carNumber + "）已出场，上次出场时间：" + parkRecord.getLeavTime());
                return "alreadyOut";
            }
            //若记录有出场时间且距当前小于15分钟，认为是场内扫码出场，因为扫码支付完成后会将当时的时间认为是出场时间
            leaveTime = parkRecord.getLeavTime();
            /*本逻辑有一个问题：若场内扫码，但超过了15分钟再出场怎么办？*/
        } catch (Exception Exc) {
            log.info(Exc.toString());
            return "errorUnknown";
        }
        //商户在第5个小时代付，然后客户在15分钟后立场，咋办？
        MerchantPayFor merchantPayFor = merchantPayForService.selectByParkRecordIdAndUuid(parkRecord.getBizUuid(), parkRecord.getId());
        if (merchantPayFor == null) {
            //最近15分钟已完成费用支付的处理过程
            PaymentRecord paymentRecord = paymentRecordService.selectByPayment(partner.getId(), parkRecord.getBizUuid(), parkLotId);
            if (null != paymentRecord) {
                int paidAmount = paymentRecord.getPaymentAmount();
                LocalDateTime fromTime = paymentRecord.getPaymentTime();
                LocalDateTime toTime = TimeUtil.getCurrentTime();
                long disSecond = calcSecondsDis(fromTime, toTime);
                boolean bPaidComplete = PaidComplete(partner.getId(), parkRecord.getBizUuid(), parkLotId);
                if ((paidAmount > 0) && (disSecond < 900) && (bPaidComplete)) return "paySuccess";
            }
        }
        //是否新能源车
        boolean newEnergyCar = parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_NEV;
        //需要支付的总金额（有可能有部分已经支付，但未在规定时间内出场）
        int feeAmount = 0;
        //可折扣的费用
        int disAmount = 0;
        //商户代付的金额
        int payForAmount = 0;
        //正常情况下应付的金额
        feeAmount = feeCalculateService.calNew(newEnergyCar, parkRecord.getParkTime(), leaveTime);
        //代付情况下应付的金额
        if ((merchantPayFor != null) && (merchantPayFor.getPayForAmount() > 0)) {
            int merchantId = merchantPayFor.getMerchantId();
            Merchant merchant = merchantService.selectById(merchantId);
            int payForLength = merchant.getParkLength();
            payForAmount = merchantPayFor.getPayForAmount();
            int feeAmountHavePayFor = feeCalculateService.calNewHavePayFor(newEnergyCar, parkRecord.getParkTime(), leaveTime, payForAmount, payForLength) + payForAmount;
            disAmount = feeAmount - feeAmountHavePayFor;
            feeAmount = feeAmountHavePayFor;
        }
        //是否特殊车辆（特殊车辆免费）
        if (parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_SPECIAL)
            disAmount = feeAmount;
        //写出入记录中的计费总额，折扣金额和应付金额（在出入记录中，应付金额不考虑已支付的，只是计费金额减去折扣金额）
        boolean bUpdateParkRecord = UpdateParkRecord(partner.getId(), parkRecord.getBizUuid(), feeAmount, disAmount, feeAmount - disAmount, parkLotId);
        if (!bUpdateParkRecord)
            log.info("[" + TimeUtil.getCurrentTime() + "]更新出入记录数据表（计费金额、折扣金额和应付金额）未成功！交易号：" + parkRecord.getBizUuid());
        //查询有没有已支付部分车费
        int paidAmount = GetPaidAmountByParkUuid(parkRecord.getPartnerId(), parkRecord.getBizUuid(), parkLotId);
        //实际应付的金额
        int dueAmount = feeAmount - disAmount - paidAmount;
        //如果应支付车费是0，返回0元支付页面
        if (dueAmount == 0) {
            //新能源车要特殊处理，主要是狄耐克的收费系统不支持东台的新能源车费率模式，此处特意写为5元，以方便出场
            if (newEnergyCar)
                SendPayInfoToTerminal(parkLotId, carNumber, "5.00", scanSource, parkRecord.getBizUuid(), parkRecord.getPosNumber());
            return "zeroParkingPay";
        }
        //正常情况返回支付结果确认页面
        else {
            //返回费用查询结果页面
            model.addAttribute("parklotName", parkLotName);
            model.addAttribute("carNumber", carNumber);
            model.addAttribute("LastOutTime", parkRecord.getLeavTime().toString());
            model.addAttribute("bizUuid", parkRecord.getBizUuid());
            model.addAttribute("startTime", parkRecord.getParkTime());
            model.addAttribute("timeLength", formatTime(leaveTime.toEpochSecond(ZoneOffset.of("+8")) - parkRecord.getParkTime().toEpochSecond(ZoneOffset.of("+8"))));
            model.addAttribute("leaveTime", leaveTime);
            model.addAttribute("feeAmount", (double) feeAmount / 100);
            model.addAttribute("disAmount", (double) disAmount / 100);
            model.addAttribute("paidAmount", (double) paidAmount / 100);
            model.addAttribute("dueAmount", (double) dueAmount / 100);
            model.addAttribute("payTimeOut", partnerParamService.selectQRCodePayTimeOut(parkRecord.getPartnerId()));
            model.addAttribute("leaveTimeOut", partnerParamService.selectQRCodeLeaveTimeOut(parkRecord.getPartnerId()));
            return "feeConfirm";
        }
    }

    @Override
    public String handleFeeQuery(FeeQueryRequest feeQueryRequest, Model model) {
        Integer parkLotId = feeQueryRequest.getParkLotId();
        String carNumber = feeQueryRequest.getCarNumber();
        String scanSource = feeQueryRequest.getScanSource();
        Integer parkPotId = feeQueryRequest.getParkPotId();
        String parkLotName = parkLotDao.selectById(parkLotId).getName();
        //返回页面中附加的信息
        model.addAttribute("parkLotId", parkLotId);
        model.addAttribute("parkLotName", parkLotName);
        model.addAttribute("parkPotId", parkPotId);
        model.addAttribute("scanSource", scanSource);
        model.addAttribute("carNumber", carNumber);
        //查找最近的入场记录
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = parkRecordClient.selectParkRecordByCarNumber(partner.getId(), parkLotId, carNumber);
        if (null == parkRecord) {
            log.info("[" + TimeUtil.getCurrentTime() + "]未找到车辆（" + carNumber + "）入场记录!");
            return "noParkingPay";
        }
        //确定出场时间，默认为是当前时间
        LocalDateTime leaveTime = TimeUtil.getCurrentTime();
        try {
            //若记录有出场时间且距当前大于15分钟，认为该记录不是本次的（本次入场未能正确识别，故该记录是上次的），此时需要管理员判断
            long tmpSecond = calcSecondsDis(parkRecord.getLeavTime(), leaveTime);
            if (tmpSecond > 900) {
                log.info("[" + TimeUtil.getCurrentTime() + "]车辆（" + carNumber + "）已出场，上次出场时间：" + parkRecord.getLeavTime());
                return "alreadyOut";
            }
            //若记录有出场时间且距当前小于15分钟，认为是场内扫码出场，因为扫码支付完成后会将当时的时间认为是出场时间
            leaveTime = parkRecord.getLeavTime();
            /*本逻辑有一个问题：若场内扫码，但超过了15分钟再出场怎么办？*/
        } catch (Exception Exc) {
            log.info(Exc.toString());
            return "errorUnknown";
        }
        //商户在第5个小时代付，然后客户在15分钟后立场，咋办？
        MerchantPayFor merchantPayFor = merchantPayForService.selectByParkRecordIdAndUuid(parkRecord.getBizUuid(), parkRecord.getId());
        if (merchantPayFor == null) {
            //最近15分钟已完成费用支付的处理过程
            PaymentRecord paymentRecord = paymentRecordService.selectByPayment(partner.getId(), parkRecord.getBizUuid(), parkLotId);
            if (null != paymentRecord) {
                int paidAmount = paymentRecord.getPaymentAmount();
                LocalDateTime fromTime = paymentRecord.getPaymentTime();
                LocalDateTime toTime = TimeUtil.getCurrentTime();
                long disSecond = calcSecondsDis(fromTime, toTime);
                boolean bPaidComplete = PaidComplete(partner.getId(), parkRecord.getBizUuid(), parkLotId);
                if ((paidAmount > 0) && (disSecond < 900) && (bPaidComplete)) return "paySuccess";
            }
        }
        //是否新能源车
        boolean newEnergyCar = parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_NEV;
        //需要支付的总金额（有可能有部分已经支付，但未在规定时间内出场）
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
        if ((merchantPayFor != null) && (merchantPayFor.getPayForAmount() > 0)) {
            int merchantId = merchantPayFor.getMerchantId();
            Merchant merchant = merchantService.selectById(merchantId);
            int payForLength = merchant.getParkLength();
            payForAmount = merchantPayFor.getPayForAmount();
            int feeAmountHavePayFor = feeCalculateService.calNewHavePayFor(newEnergyCar, parkRecord.getParkTime(), leaveTime, payForAmount, payForLength) + payForAmount;
            disAmount = feeAmount - feeAmountHavePayFor;
            feeAmount = feeAmountHavePayFor;
        }
        //是否特殊车辆（特殊车辆免费）
        if (parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_SPECIAL)
            disAmount = feeAmount;
        //写出入记录中的计费总额，折扣金额和应付金额（在出入记录中，应付金额不考虑已支付的，只是计费金额减去折扣金额）
        boolean bUpdateParkRecord = UpdateParkRecord(partner.getId(), parkRecord.getBizUuid(), feeAmount, disAmount, feeAmount - disAmount, parkLotId);
        if (!bUpdateParkRecord)
            log.info("[" + TimeUtil.getCurrentTime() + "]更新出入记录数据表（计费金额、折扣金额和应付金额）未成功！交易号：" + parkRecord.getBizUuid());
        //查询有没有已支付部分车费
        int paidAmount = GetPaidAmountByParkUuid(parkRecord.getPartnerId(), parkRecord.getBizUuid(), parkLotId);
        //实际应付的金额
        int dueAmount = feeAmount - disAmount - paidAmount;
        //如果应支付车费是0，返回0元支付页面
        if (dueAmount == 0) {
            //新能源车要特殊处理，主要是狄耐克的收费系统不支持东台的新能源车费率模式，此处特意写为5元，以方便出场
            if (newEnergyCar)
                SendPayInfoToTerminal(parkLotId, carNumber, "5.00", scanSource, parkRecord.getBizUuid(), parkRecord.getPosNumber());
            return "zeroParkingPay";
        }
        //正常情况返回支付结果确认页面
        else {
            //返回费用查询结果页面
//            model.addAttribute("parklotName", parkLotName);
//            model.addAttribute("carNumber", carNumber);
//            model.addAttribute("LastOutTime", parkRecord.getLeavTime().toString());
            model.addAttribute("bizUuid", parkRecord.getBizUuid());
            model.addAttribute("startTime", parkRecord.getParkTime());
            model.addAttribute("timeLength", formatTime(leaveTime.toEpochSecond(ZoneOffset.of("+8")) - parkRecord.getParkTime().toEpochSecond(ZoneOffset.of("+8"))));
            model.addAttribute("leaveTime", leaveTime);
            model.addAttribute("feeAmount", (double) feeAmount / 100);
            model.addAttribute("disAmount", (double) disAmount / 100);
            model.addAttribute("paidAmount", (double) paidAmount / 100);
            model.addAttribute("dueAmount", (double) dueAmount / 100);
            model.addAttribute("payTimeOut", partnerParamService.selectQRCodePayTimeOut(parkRecord.getPartnerId()));
            model.addAttribute("leaveTimeOut", partnerParamService.selectQRCodeLeaveTimeOut(parkRecord.getPartnerId()));
            return "feeConfirm";
        }
    }

    @Override
    public Map<String, Object> handlePay(PayRequest payRequest, HttpSession session) {
        //返回的JSON
        Map<String, Object> resultObject = new HashMap<>();
        resultObject.put("ERRCODE", 0);
        resultObject.put("ERRMSG", "");
        resultObject.put("redirectUrl", "");
        //判断用户是否是重复提交
        if (isRepeatSubmit(payRequest, session)) {
            resultObject.put("ERRCODE", 1);
            resultObject.put("ERRMSG", "重复提交支付请求");
            return resultObject;
        } else {
            session.removeAttribute("repeatToken");
            String scanSource = payRequest.getScanSource();
            Integer parkLotId = payRequest.getParkLotId();
            String dueAmount = payRequest.getDueAmount();
            //车辆出入表park_record中的biz_uuid，对应支付数据库的payment_source_num字段
            String strRemark2 = String.format("%04d", parkLotId) + payRequest.getBizUuid();
            //交易超时时间（5分钟）
            long timeTimeout = System.currentTimeMillis() + 5 * 60 * 1000;
            SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
            String strPayTimeout = sdf.format(new Date(timeTimeout));
            String dueAmountTime = sdf.format(new Date());
            //交易号，每扫一次新生成一个
            String[] idd = UUID.randomUUID().toString().split("-");
            String strOrderId = idd[0] + idd[1] + idd[4];
            //判断同笔支付是否正在进行
            //        String strPayingOrderId = doPayCacheOperator.getPaymentRecord(strRemark2);
            //    	if("".equals(strPayingOrderId))
            //    	{
            //    		//向缓存写入【正在支付】的标志
            //    		doPayCacheOperator.putPaymentRecord(strRemark2, strOrderId);
            //    	}
            //    	else
            //    	{
            //    		//沿用以前的唯一交易码
            //    		strOrderId = strPayingOrderId;
            //    	}
            //如果扫码方式是云闪付，返回的重定向页面转到云闪付的相关处理函数
            if (scanSource.equals(PaymentRecordConstant.EXT_PAYMODE_UNIONPAY)) {
                String redirectUrl = doCloudPay(dueAmount, strOrderId, strRemark2, dueAmountTime, parkLotId);
                resultObject.put("redirectUrl", redirectUrl);
                return resultObject;
            }
            //根据停车场ID查询得到对应的柜台号与公钥
            ParkLotCcb parklotCcb = parkLotCcbService.selectOne(parkLotId);
            if (null == parklotCcb) {
                log.info("[" + TimeUtil.getCurrentTime() + "]未找到与停车场对应的公钥！" + parkLotId);
                resultObject.put("ERRCODE", 1);
                resultObject.put("ERRMSG", "未找到与停车场对应的公钥【" + parkLotId + "】");
                resultObject.put("redirectUrl", "errorUnknownPos");
                return resultObject;
            }
            String strSecMerID = parklotCcb.getPosId();
            String strPosPub = parklotCcb.getPosPub();
            strPosPub = strPosPub.substring(strPosPub.length() - 30);
            //以下为验签字符串
            StringBuffer tmp = new StringBuffer();
            tmp.append("MERCHANTID=");
            tmp.append(PayConstants.strMerID);
            tmp.append("&POSID=");
            tmp.append(strSecMerID);
            tmp.append("&BRANCHID=");
            tmp.append(PayConstants.strBranchID);
            tmp.append("&ORDERID=");
            tmp.append(strOrderId);
            tmp.append("&PAYMENT=");
            tmp.append(dueAmount);
            tmp.append("&CURCODE=");
            tmp.append(PayConstants.strCurCode);
            tmp.append("&TXCODE=");
            tmp.append(PayConstants.strTxCode);
            tmp.append("&REMARK1=");
            tmp.append(scanSource);
            tmp.append("&REMARK2=");
            tmp.append(strRemark2);
            tmp.append("&RETURNTYPE=");
            tmp.append(PayConstants.strReturnType);
            tmp.append("&TIMEOUT=");
            tmp.append(strPayTimeout);
            tmp.append("&PUB=");
            tmp.append(strPosPub);
            //以下为Post的字符串
            Map map = new HashMap();
            map.put("CCB_IBSVersion", "V6");                                            //必输项
            map.put("MERCHANTID", PayConstants.strMerID);                //商户代码
            map.put("BRANCHID", PayConstants.strBranchID);                //分行代码
            map.put("POSID", strSecMerID);                                            //柜台代码
            map.put("ORDERID", strOrderId);                                            //订单号
            map.put("PAYMENT", dueAmount);                                        //支付金额
            map.put("CURCODE", PayConstants.strCurCode);                    //币种
            map.put("TXCODE", PayConstants.strTxCode);                        //交易代码
            map.put("REMARK1", scanSource);                                        //备注1
            map.put("REMARK2", strRemark2);                                        //备注2
            map.put("RETURNTYPE", PayConstants.strReturnType);            //返回类型
            map.put("TIMEOUT", strPayTimeout);                                    //订单超时时间
            map.put("MAC", PayMD5.md5Str(tmp.toString()));
            //请求二维码生成链接串（第一次请求：获取二维码的地址）
            //System.out.println("[" + map.toString() + "]");

            String ret = payHttpClient.httpPost(map); // 在payHttpClient添加一个新方法
            PayQrUrl qrurl = JSON.parseObject(ret, PayQrUrl.class);
            if (!qrurl.getSUCCESS().equals("true")) {
                log.info("[" + TimeUtil.getCurrentTime() + "]支付未成功！未能获取动态二维码！原因未知！");
                resultObject.put("ERRCODE", 1);
                resultObject.put("ERRMSG", "支付未成功！未能获取动态二维码！原因未知！【" + parkLotId + "】");
                resultObject.put("redirectUrl", "errorUnknown");
                return resultObject;
            }
            //请求二维码生成链接串（第二次请求：获取二维码的串）
            ret = payHttpClient.httpGet(qrurl.getPAYURL(), "UTF-8");

            qrurl = JSON.parseObject(ret, PayQrUrl.class);
            if (!qrurl.getSUCCESS().equals("true")) {
                log.info("[" + TimeUtil.getCurrentTime() + "]支付未成功！但已获取动态二维码！原因未知！");
                resultObject.put("ERRCODE", 1);
                resultObject.put("ERRMSG", "支付未成功！但已获取动态二维码！原因未知！【" + parkLotId + "】");
                resultObject.put("redirectUrl", "errorUnknown");
                return resultObject;
            }
            //最后一次确认，防止重复支付
            String strFeeAmount = payRequest.getDueAmount();
            int paidAmount = GetPaidAmountByParkUuid(partnerService.selectByCode("001").getId(), payRequest.getBizUuid(), parkLotId) / 100;
            if (Integer.parseInt(strFeeAmount) == paidAmount) {
                resultObject.put("ERRCODE", 0);
                resultObject.put("ERRMSG", "支付成功！");
                resultObject.put("redirectUrl", "paySuccess");
                return resultObject;
            }
            //解析，调起支付页面
            String strQrUrl = qrurl.getQRURL();
            strQrUrl = strQrUrl.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
            try {
                strQrUrl = URLDecoder.decode(strQrUrl, "UTF-8");
                resultObject.put("ERRCODE", 0);
                resultObject.put("ERRMSG", "支付成功！");
                resultObject.put("redirectUrl", strQrUrl);
            } catch (Exception exc) {
                log.info("[" + TimeUtil.getCurrentTime() + "]二维码地址解析错误！原因未知！");
                resultObject.put("ERRCODE", 1);
                resultObject.put("ERRMSG", "二维码地址解析错误！原因未知！【" + parkLotId + "】");
                resultObject.put("redirectUrl", "errorUnknown");
                return resultObject;
            }
        }
        return resultObject;
    }

    @Override
    public void handlePayCallback(Map<String, String> request) {
        String strResult = request.get("SUCCESS");
        if (!strResult.equals("Y")) return;
        //哪种扫描方式
        String scanSource = request.get("REMARK1");
        //支付的金额
        String strPayment = request.get("PAYMENT");
        if (strPayment.startsWith(".")) strPayment = "0" + strPayment;
        double dPayment = Integer.parseInt(strPayment) * 100;
        int paymentAmount = (int) dPayment;

        //-------------------------------------------------------处理H5（支付宝）包月支付（开始）---------------------------------------------------
        if (scanSource.equals("22")) {
            //包月的ID
            String monthlyId = request.get("REMARK2");
            try {
                //写数据库
                MonthlyCarInfo monthlyCarInfo = monthlyCarInfoService.selectById(Integer.parseInt(monthlyId));
                monthlyCarInfo.setPaymentAmount(paymentAmount);
                monthlyCarInfo.setPaymentTime(TimeUtil.getCurrentTime());
                monthlyCarInfo.setPaymentType(22);
                monthlyCarInfo.setStatus(2);
                monthlyCarInfoService.UpdateMonthlyCarInfo(monthlyCarInfo);
            } catch (Exception Exc) {
                log.info(Exc.toString());
            }
            return;
        }
        //-------------------------------------------------------处理H5（支付宝）包月支付（结束）---------------------------------------------------

        //------------------------------------------------------处理正常的扫码支付（开始）---------------------------------------------------------
        //车辆出入的uuid
        String strRemark2 = request.get("REMARK2");
        //从缓存中移除【正在支付】的标志
        paymentRecordCache.deletePaymentRecord(strRemark2);
        Integer parkLotId = Integer.parseInt(strRemark2.substring(0, 4));
        String strParkUuid = strRemark2.substring(4);
        //交易号
        String strBizUuid = request.get("ORDERID");
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partner.getId(), strParkUuid, parkLotId);
        int orgId = parkRecord.getOrgId();
        int parkPotId = parkRecord.getParkParkPotId();
        String strPosNumber = String.valueOf(parkRecord.getPosNumber());
        String carNumber = parkRecord.getCarNumber();
        PaymentRecord paymentRecord = paymentRecordService.selectSameRecord(partner.getId(), parkLotId, strParkUuid, strBizUuid, paymentAmount);
        if (null == paymentRecord) {
            //线上缴费信息下发到道闸系统
            //新能源车为了保持和岗亭系统一致，此处在paymentAmount加上1元
            boolean newEnergyCar = parkRecord.getParkType() == ParkingConstant.ACTION_TYPE_PARK_NEV;
            if (newEnergyCar) paymentAmount += 100;
            boolean bSendPayInfoToTerminal = SendPayInfoToTerminal(parkLotId, carNumber, strPayment, scanSource, strParkUuid, strPosNumber);
            if (!bSendPayInfoToTerminal)
                log.info("[" + TimeUtil.getCurrentTime() + "]下发线上缴费信息到停车场未成功！原因未知！");
            if (newEnergyCar) paymentAmount -= 100;
            //写数据库支付表
            boolean bInsertPaymentRecord = insertPaymentRecord(partner.getId(), orgId, parkLotId, parkPotId, strBizUuid, carNumber, scanSource, paymentAmount, 0, strParkUuid);
            if (!bInsertPaymentRecord)
                log.info("[" + TimeUtil.getCurrentTime() + "]插入支付记录数据表未成功！原因未知！");
            //写数据库出入记录表
            boolean bUpdateParkRecord = updateParkRecord(partner.getId(), strParkUuid, paymentAmount, scanSource, parkLotId);
            if (!bUpdateParkRecord) log.info("[" + TimeUtil.getCurrentTime() + "]更新出入记录数据表未成功！原因未知！");
            if (!bInsertPaymentRecord || (!bUpdateParkRecord)) return;
            if (!PaidComplete(partner.getId(), strParkUuid, parkLotId)) return;
        }
        //------------------------------------------------------处理正常的扫码支付（结束）---------------------------------------------------------
    }

    @Override
    public void handleCloudPayCallback(Map<String, String> request) {
        String strResultCode = request.get("respCode");
        if (!strResultCode.equals("00")) return;
        String strResultMsg = request.get("respMsg");
        log.info("返回的通知码【" + strResultCode + "】；通知消息【" + strResultMsg + "】");
        //交易号
        String strBizUuid = request.get("orderId");
        //车辆进出的Uuid，从上送时候的保留字段获取
        String strRemark2 = request.get("reqReserved");
        Integer parkLotId = Integer.parseInt(strRemark2.substring(0, 4));
        String strParkUuid = strRemark2.substring(4);
        //扫码方式
        String scanSource = PaymentRecordConstant.EXT_PAYMODE_UNIONPAY;
        //交易金额
        String strPayment = request.get("txnAmt");

        int paymentAmount = Integer.parseInt(strPayment);
        Partner partner = partnerService.selectByCode("001");
        ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partner.getId(), strParkUuid, parkLotId);
        int orgId = parkRecord.getOrgId();
        int parkPotId = parkRecord.getParkParkPotId();
        String strPosNumber = String.valueOf(parkRecord.getPosNumber());
        String carNumber = parkRecord.getCarNumber();
        //查看该交易号有没有支付记录
        PaymentRecord paymentRecord = paymentRecordService.selectByUuid(partner.getId(), strBizUuid);
        if (null == paymentRecord) {
            //线上缴费信息下发到道闸系统
            boolean bSendPayInfoToTerminal = SendPayInfoToTerminal(parkLotId, carNumber, Integer.toString(paymentAmount / 100), scanSource, strParkUuid, strPosNumber);
            if (!bSendPayInfoToTerminal)
                log.info("[" + TimeUtil.getCurrentTime() + "]下发线上缴费信息到停车场未成功！原因未知！");
            //写数据库支付表
            boolean bInsertPaymentRecord = insertPaymentRecord(partner.getId(), orgId, parkLotId, parkPotId, strBizUuid, carNumber, scanSource, paymentAmount, 0, strParkUuid);
            if (!bInsertPaymentRecord)
                log.info("[" + TimeUtil.getCurrentTime() + "]插入支付记录数据表未成功！原因未知！");
            //写数据库出入记录表
            boolean bUpdateParkRecord = updateParkRecord(partner.getId(), strParkUuid, paymentAmount, scanSource, parkLotId);
            if (!bUpdateParkRecord) log.info("[" + TimeUtil.getCurrentTime() + "]更新出入记录数据表未成功！原因未知！");
            if (!PaidComplete(partner.getId(), strParkUuid, parkLotId))
                log.info("[" + TimeUtil.getCurrentTime() + "]未能完全支付！原因未知！");
            if ((scanSource.equals("12")) || (scanSource.equals("32"))) return;
        }
    }

    //查询正在出口的车牌号
    private String GetOutGateCarNumber(int parkLotGateId) {
        String strResult = "";
        try {
            ParkLotGate parkLotGate = parkLotGateCache.getParkLotGate(parkLotGateId);
            if (null == parkLotGate) return strResult;
            strResult = parkLotGate.getRemark();
            //log.info("【出口车牌号获取：】" + strResult);
            this.parkLotGateCache.deleteParkLotGate(parkLotGateId);
        } catch (Exception Exc) {
            log.info("[" + TimeUtil.getCurrentTime() + "]获取出口处的车牌号失败:" + Exc.toString());
        }
        return strResult;
    }

    //计算时间差
    private long calcSecondsDis(LocalDateTime parkTime, LocalDateTime outTime) {
        long disTime = outTime.toEpochSecond(ZoneOffset.of("+8")) - parkTime.toEpochSecond(ZoneOffset.of("+8"));
        //long day = disTime / (24 * 60 * 60 * 1000);
        //long hour = (disTime / (60 * 60 * 1000) - day * 24);
        //long min = ((disTime / (60 * 1000)) - day * 24 * 60 - hour * 60);
        //long s = (disTime / 1000 - day * 24 * 60 * 60 - hour * 60 * 60 - min * 60);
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

    //向停车场下发线上支付成功信息
    private boolean SendPayInfoToTerminal(Integer parkLotId, String carNumber, String payAmount, String payMode, String strBizUuid, String strParkBizSn) {
        boolean bResult = true;
        try {
            //发送请求的字符串
            Map<String, Object> map = new HashMap<>();
            map.put("service", "send_payresult");
            map.put("parklot_id", parkLotId);
            map.put("car_number", carNumber);
            map.put("price", payAmount);
            map.put("order_id", strBizUuid);
            map.put("parking_serial", strParkBizSn);
            map.put("pay_mode", payMode);
            String strOut = JSON.toJSONString(map);

            bResult = sendInfo(strOut);
        } catch (Exception Exc) {
            log.info("[" + TimeUtil.getCurrentTime() + "]向停车场下发线上支付结果失败:" + Exc.toString());
            bResult = false;
        }
        return bResult;
    }

    //格式化时间
    public static String formatTime(long formatTime) {
        String time = "";
        long m = formatTime / 1000;
        long hour = m / 3600;
        long minute = (m - hour * 3600) / 60;
        long second = m - hour * 3600 - minute * 60;
        if (hour > 0) time = hour + "小时" + minute + "分" + second + "秒";
        else if (minute > 0) time = minute + "分" + second + "秒";
        else time = second + "秒";

        return time;
    }

    //发送消息体
    private boolean sendInfo(String strOut) {
        boolean bResult = true;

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

        return bResult;
    }

    //包月车的进场时间
    private LocalDateTime GetMonthlyCarParkTime(ParkRecord parkRecord) {
        LocalDateTime parkTime = parkRecord.getParkTime();

        try {
            MonthlyCarInfo monthlyCarInfo = monthlyCarInfoService.selectById(parkRecord.getMonthlyCarId());
            LocalDateTime dateEnd = monthlyCarInfo.getEndDate();
            if (dateEnd.isAfter(parkRecord.getParkTime()) && dateEnd.isBefore(TimeUtil.getCurrentTime())) ;
            {
                parkTime = monthlyCarInfo.getEndDate().plusDays(1);
            }
        } catch (Exception Exc) {
            log.info(Exc.toString());
        }

        return parkTime;
    }

    private boolean isRepeatSubmit(PayRequest request, HttpSession session) {
        String client_token = request.getRepeatToken();
        //如果用户提交的表单数据中没有token，则用户是重复提交了表单
        if (client_token == null) return true;
        //取出存储在Session中的token
        String server_token = session.getAttribute("repeatToken").toString();
        //如果当前用户的Session中不存在Token(令牌)，则用户是重复提交了表单
        if (server_token == null) return true;
        //存储在Session中的Token(令牌)与表单提交的Token(令牌)不同，则用户是重复提交了表单
        if (!client_token.equals(server_token)) return true;

        return false;
    }

    //更新出入记录中的已支付信息
    private boolean updateParkRecord(int partnerId, String bizUuid, int payment, String scanSource, Integer parkLotId) {
        try {
            //已有记录
            ParkRecord parkRecord = parkRecordClient.selectParkRecordByBizUUID(partnerId, bizUuid, parkLotId);
            int dueAmount = parkRecord.getDueAmount();
            int paidAmount = parkRecord.getPaymentAmount();
            int paidDiscount = parkRecord.getPaymentDiscount();
            //更新的内容
            ParkRecord newParkRecord = new ParkRecord();
            newParkRecord.setPartnerId(partnerId);
            newParkRecord.setParkLotId(parkLotId);
            newParkRecord.setBizUuid(bizUuid);
            payment += paidAmount;
            newParkRecord.setPaymentAmount(payment);
//	        if(leavTime.equals("1900-01-01 00:00:00"))
//	        {
//	        	Date timeLeav = new Date();
//	        	long tParkLength = calcSecondsDis(parkRecord.getParkTime(),timeLeav);
//	        	newParkRecord.setLeavTime(timeLeav);
//	        	newParkRecord.setParkingTimeLength(tParkLength);
//	        }
            if (dueAmount > (payment + paidDiscount)) {
                //已支付的金额+支付折扣<应支付的金额，则状态依然为支付未完成
                newParkRecord.setArrearAmount(dueAmount - payment - paidDiscount);
                newParkRecord.setArrearStatus(ParkRecordConstant.ARREAR_STATUS_UNCOMPLETE);
            } else {
                newParkRecord.setArrearAmount(0);
                newParkRecord.setArrearStatus(ParkRecordConstant.ARREAR_STATUS_COMPLETE);
            }
            parkRecordClient.updateParkByBizUuid(newParkRecord);
        } catch (Exception Exc) {
            return false;
        }
        return true;
    }

    //插入新的支付记录
    private boolean insertPaymentRecord(int partnerId, int orgId, int parkLotId, int parkPotId, String bizUuid, String carNumber, String payMode, int payAmount, int disAmount, String parkUuid) {
        Date nowTime = new Date();
        PaymentRecord paidRecord = new PaymentRecord();
        paidRecord.setPartnerId(partnerId);
        paidRecord.setOrgId(orgId);
        paidRecord.setParkLotId(parkLotId);
        paidRecord.setParkpotId(parkPotId);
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
        String strPayMode = payMode.substring(0, 1) + "1";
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
        try {
            paymentRecordService.savePaymentRecord(paidRecord);
        } catch (Exception Exc) {
            return false;
        }
        return true;
    }


    /* --------------以下代码为云闪付的支付分支------------------------- */
    static {
        try {
            Security.addProvider(new BouncyCastleProvider());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    //正式支付分支-银联云闪付
    private String doCloudPay(String paymentAmount, String paymentOrderId, String bizUuid, String paymentTime, Integer parkLotId) {
        String strResult = "";

        /**商户的相关参数**/
        //商户号(鼓楼)
        String merId = "89832097523010E";
        //交易金额，单位为:分
        Double dPaymentAmount = (double) (Integer.parseInt(paymentAmount) * 100);
        int iPaymentAmount = dPaymentAmount.intValue();
        String txnAmt = String.valueOf(iPaymentAmount);
        //订单号
        String orderId = paymentOrderId;
        //订单发起事件
        String txnTime = paymentTime;
        //终端号(柜台号)
        String termId = "01080209";
        //车辆进出的Uuid
        //String reqReserved = String.format("%04d",Integer.parseInt(parkLotId)) + bizUuid;
        String reqReserved = bizUuid;
        Map<String, String> contentData = new HashMap<String, String>();
        /***银联全渠道系统，产品参数，除了encoding自行选择外其他不需修改***/
        //版本号(全渠道默认值)
        contentData.put("version", "5.1.0");
        //字符集编码 可以使用UTF-8,GBK两种方式
        contentData.put("encoding", "UTF-8");
        //签名方法
        contentData.put("signMethod", "01");
        //交易类型 01:消费
        contentData.put("txnType", "01");
        //交易子类 07：申请消费二维码
        contentData.put("txnSubType", "07");
        //填写000000
        contentData.put("bizType", "000000");
        //渠道类型 08手机
        contentData.put("channelType", "08");
        /***商户接入参数***/
        //商户号码，请改成自己申请的商户号或者open上注册得来的777商户号测试
        contentData.put("merId", merId);
        //柜台号，终端号
        contentData.put("termId", termId);
        //接入类型，商户接入填0 ，不需修改（0：直连商户， 1： 收单机构 2：平台商户）
        contentData.put("accessType", "0");
        //商户订单号，8-40位数字字母，不能含“-”或“_”，可以自行定制规则
        contentData.put("orderId", orderId);
        //车辆进出的Uuid
        contentData.put("reqReserved", reqReserved);
        //订单发送时间，取系统时间，格式为YYYYMMDDhhmmss，必须取当前时间，否则会报txnTime无效
        contentData.put("txnTime", txnTime);
        //交易金额 单位为分，不能带小数点
        contentData.put("txnAmt", txnAmt);
        //contentData.put("txnAmt", "1");
        //境内商户固定 156 人民币
        contentData.put("currencyCode", "156");
        //支付结果通知地址
        contentData.put("backUrl", "http://218.206.153.37:8534/hlyy-parking-webBHcloudpayresult");
        //过滤报文中的空格
        contentData = filterBlank(contentData);
        /**对请求参数进行签名并发送http post请求，接收同步应答报文**/
        //报文中certId,signature的值是在signData方法中获取并自动赋值的，只要证书配置正确即可。
        Map<String, String> reqData = cloudSign(contentData, "UTF-8");
        //交易请求url
        String requestAppUrl = "https://gateway.95516.com/gateway/api/backTransReq.do";
        //发送请求报文并接受同步应答（默认连接超时时间30秒，读取返回结果超时时间30秒）;
        //这里调用signData之后，调用submitUrl之前不能对submitFromData中的键值对做任何修改，如果修改会导致验签不通过
        Map<String, String> rspData = postCloud(reqData, requestAppUrl, "UTF-8");
        /**对应答码的处理，请根据您的业务逻辑来编写程序,以下应答码处理逻辑仅供参考------------->**/
        if (!rspData.isEmpty()) {
            String respCode = rspData.get("respCode");
            //log.info("应答码【" + respCode + "】");
            //log.info(rspData.toString());
            if (("00").equals(respCode)) {
                //成功,获取tn号
                //String tn = resmap.get("tn");

                //解析获取到的二维码
                strResult = rspData.get("qrCode");
                strResult = strResult.replaceAll("%(?![0-9a-fA-F]{2})", "%25");
                try {
                    strResult = URLDecoder.decode(strResult, "UTF-8");
                } catch (Exception exc) {
                    log.info("[" + TimeUtil.getCurrentTime() + "]二维码地址解析错误！原因未知！");
                    return "errorUnknown";
                }
            } else {
                //其他应答码为失败请排查原因或做失败处理
            }
        } else {
            log.info("未获取到返回报文或返回http状态码非200");
            strResult = "errorUnknown";
        }

        return strResult;
    }

    //过滤请求报文中的空字符串或者空字符串
    private Map<String, String> filterBlank(Map<String, String> contentData) {
        Map<String, String> submitFromData = new HashMap<String, String>();
        Set<String> keyset = contentData.keySet();

        for (String key : keyset) {
            String value = contentData.get(key);
            if (value != null && !"".equals(value.trim())) {
                //对value值进行去除前后空处理
                submitFromData.put(key, value.trim());
            }
        }
        return submitFromData;
    }

    //银联云闪付与要用到的签名
    private Map<String, String> cloudSign(Map<String, String> data, String encoding) {
        //设置签名证书序列号
        data.put("certId", getSignCertId());
        //将Map信息转换成key1=value1&key2=value2的形式
        String stringData = coverMap2String(data);
        //log.info("打印待签名请求报文串（交易返回11验证签名失败时可以用来同正确的进行比对）:[" + stringData + "]");
        byte[] byteSign = null;
        String stringSign = null;
        //通过SHA256进行摘要并转16进制
        byte[] signDigest = sha256X16(stringData, encoding);
        //log.info("打印摘要（交易返回11验证签名失败可以用来同正确的进行比对）:[" + new String(signDigest)+ "]");
        try {
            byteSign = base64Encode(signBySoft256(getSignCertPrivateKey(), signDigest));
            stringSign = new String(byteSign);
            //设置签名域值
            data.put("signature", stringSign);
        } catch (IOException e) {
            log.error("InitSignCert Error", e);
            return null;
        } catch (Exception e) {
            log.error("getSignCertId Error", e);
            return null;
        }

        return data;
    }

    private String getSignCertId() {
        try {
            //注意：证书的路径和证书的密码
            KeyStore keyStore = getKeyInfo("/usr/local/cloudpay/26.pfx", "654321", "PKCS12");
            Enumeration<String> aliasenum = keyStore.aliases();
            String keyAlias = null;
            if (aliasenum.hasMoreElements()) {
                keyAlias = aliasenum.nextElement();
            }
            X509Certificate cert = (X509Certificate) keyStore.getCertificate(keyAlias);
            return cert.getSerialNumber().toString();
        } catch (IOException e) {
            log.error("InitSignCert Error", e);
            return null;
        } catch (Exception e) {
            log.error("getSignCertId Error", e);
            return null;
        }
    }

    //将Map中的数据转换成key1=value1&key2=value2的形式 不包含签名域signature
    public static String coverMap2String(Map<String, String> data) {
        TreeMap<String, String> tree = new TreeMap<String, String>();
        Iterator<Map.Entry<String, String>> it = data.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, String> en = it.next();
            if ("signature".equals(en.getKey().trim())) {
                continue;
            }
            tree.put(en.getKey(), en.getValue());
        }
        it = tree.entrySet().iterator();
        StringBuffer sf = new StringBuffer();
        while (it.hasNext()) {
            Map.Entry<String, String> en = it.next();
            sf.append(en.getKey() + "=" + en.getValue() + "&");
        }
        return sf.substring(0, sf.length() - 1);
    }

    //sha256计算后进行16进制转换
    private byte[] sha256X16(String data, String encoding) {
        byte[] bytes = sha256(data, encoding);
        StringBuilder sha256StrBuff = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if (Integer.toHexString(0xFF & bytes[i]).length() == 1) {
                sha256StrBuff.append("0").append(Integer.toHexString(0xFF & bytes[i]));
            } else {
                sha256StrBuff.append(Integer.toHexString(0xFF & bytes[i]));
            }
        }
        try {
            return sha256StrBuff.toString().getBytes(encoding);
        } catch (Exception e) {
            return null;
        }
    }

    //sha256计算
    private byte[] sha256(String datas, String encoding) {
        try {
            return sha256(datas.getBytes(encoding));
        } catch (Exception e) {
            return null;
        }
    }

    //sha256计算.
    private byte[] sha256(byte[] data) {
        MessageDigest md = null;
        try {
            md = MessageDigest.getInstance("SHA-256");
            md.reset();
            md.update(data);
            return md.digest();
        } catch (Exception e) {
            return null;
        }
    }

    private byte[] signBySoft256(PrivateKey privateKey, byte[] data) throws Exception {
        byte[] result = null;
        Signature st = Signature.getInstance("SHA256withRSA", "BC");
        st.initSign(privateKey);
        st.update(data);
        result = st.sign();
        return result;
    }

    private byte[] base64Encode(byte[] inputByte) throws IOException {
        return Base64.encodeBase64(inputByte);
    }

    //通过keyStore 获取私钥签名证书PrivateKey对象
    private PrivateKey getSignCertPrivateKey() {
        try {
            //注意：证书的路径和证书的密码
            KeyStore keyStore = getKeyInfo("/usr/local/cloudpay/26.pfx", "654321", "PKCS12");
            Enumeration<String> aliasenum = keyStore.aliases();
            String keyAlias = null;
            if (aliasenum.hasMoreElements()) {
                keyAlias = aliasenum.nextElement();
            }
            PrivateKey privateKey = (PrivateKey) keyStore.getKey(keyAlias, "0000".toCharArray());
            return privateKey;
        } catch (IOException e) {
            log.error("InitSignCert Error", e);
            return null;
        } catch (KeyStoreException e) {
            log.error("getSignCertPrivateKey Error", e);
            return null;
        } catch (UnrecoverableKeyException e) {
            log.error("getSignCertPrivateKey Error", e);
            return null;
        } catch (NoSuchAlgorithmException e) {
            log.error("getSignCertPrivateKey Error", e);
            return null;
        }
    }

    /**
     * 将签名私钥证书文件读取为证书存储对象
     *
     * @param pfxkeyfile 证书文件名
     * @param keypwd     证书密码
     * @param type       证书类型
     * @return 证书对象
     * @throws IOException
     */
    private KeyStore getKeyInfo(String pfxkeyfile, String keypwd, String type) throws IOException {
        //log.info("加载签名证书==>" + pfxkeyfile);
        FileInputStream fis = null;
        try {
            KeyStore ks = KeyStore.getInstance(type, "BC");
            //log.info("Load RSA CertPath=[" + pfxkeyfile + "],Pwd=["+ keypwd + "],type=["+type+"]");
            fis = new FileInputStream(pfxkeyfile);
            char[] nPassword = null;
            nPassword = null == keypwd || "".equals(keypwd.trim()) ? null : keypwd.toCharArray();
            if (null != ks) {
                ks.load(fis, nPassword);
            }
            return ks;
        } catch (Exception e) {
            log.error("getKeyInfo Error", e);
            return null;
        } finally {
            if (null != fis) fis.close();
        }
    }

    //功能：后台交易提交请求报文并接收同步应答报文<br>
    private Map<String, String> postCloud(Map<String, String> reqData, String reqUrl, String encoding) {
        Map<String, String> rspData = new HashMap<String, String>();
        //log.info("请求银联地址:" + reqUrl);
        //发送后台请求数据
        //连接超时时间，读超时时间（可自行判断，修改）
        CloudPayHttpClient hc = new CloudPayHttpClient(reqUrl, 30000, 30000);
        try {
            int status = hc.send(reqData, encoding);
            if (200 == status) {
                String resultString = hc.getResult();
                if (null != resultString && !"".equals(resultString)) {
                    //将返回结果转换为map
                    Map<String, String> tmpRspData = convertResultStringToMap(resultString);
                    rspData.putAll(tmpRspData);
                }
            } else {
                log.info("返回http状态码[" + status + "]，请检查请求报文或者请求地址是否正确");
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
        return rspData;
    }

    //将形如key=value&key=value的字符串转换为相应的Map对象
    private Map<String, String> convertResultStringToMap(String result) {
        Map<String, String> map = null;

        if (result != null && !"".equals(result.trim())) {
            if (result.startsWith("{") && result.endsWith("}")) {
                result = result.substring(1, result.length() - 1);
            }
            map = parseQString(result);
        }

        return map;
    }

    private Map<String, String> parseQString(String str) {
        Map<String, String> map = new HashMap<String, String>();
        int len = str.length();
        StringBuilder temp = new StringBuilder();
        char curChar;
        String key = null;
        boolean isKey = true;
        boolean isOpen = false;//值里有嵌套
        char openName = 0;
        if (len > 0) {
            for (int i = 0; i < len; i++) {
                //遍历整个带解析的字符串
                curChar = str.charAt(i);
                //取当前字符
                if (isKey) {
                    //如果当前生成的是key
                    if (curChar == '=') {
                        //如果读取到=分隔符
                        key = temp.toString();
                        temp.setLength(0);
                        isKey = false;
                    } else {
                        temp.append(curChar);
                    }
                } else {
                    //如果当前生成的是value
                    if (isOpen) {
                        if (curChar == openName) {
                            isOpen = false;
                        }
                    } else {
                        //如果没开启嵌套
                        if (curChar == '{') {
                            //如果碰到，就开启嵌套
                            isOpen = true;
                            openName = '}';
                        }
                        if (curChar == '[') {
                            isOpen = true;
                            openName = ']';
                        }
                    }

                    if (curChar == '&' && !isOpen) {
                        //如果读取到&分割符,同时这个分割符不是值域，这时将map里添加
                        putKeyValueToMap(temp, isKey, key, map);
                        temp.setLength(0);
                        isKey = true;
                    } else {
                        temp.append(curChar);
                    }
                }
            }
            putKeyValueToMap(temp, isKey, key, map);
        }
        return map;
    }

    private void putKeyValueToMap(StringBuilder temp, boolean isKey, String key, Map<String, String> map) {
        if (isKey) {
            key = temp.toString();
            if (key.length() == 0) {
                throw new RuntimeException("QString format illegal");
            }
            map.put(key, "");
        } else {
            if (key.length() == 0) {
                throw new RuntimeException("QString format illegal");
            }
            map.put(key, temp.toString());
        }
    }
    /*----------------------云闪付的支付分支代码结束---------------------------*/
}
