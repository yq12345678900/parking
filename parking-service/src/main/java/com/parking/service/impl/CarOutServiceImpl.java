package com.parking.service.impl;

import com.parking.common.cache.ParkLotGateCache;
import com.parking.common.clients.ParkPaymentClient;
import com.parking.common.clients.ParkRecordClient;
import com.parking.common.pojo.ParkLotGate;
import com.parking.common.pojo.ParkRecord;
import com.parking.common.pojo.Partner;
import com.parking.pojo.CarOutRequest;
import com.parking.common.pojo.Merchant;
import com.parking.common.pojo.MerchantPayFor;
import com.parking.common.pojo.UnconsciousPayRequest;
import com.parking.service.CarOutService;
import com.parking.common.service.MerchantPayForService;
import com.parking.common.service.MerchantService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Slf4j
@Service
public class CarOutServiceImpl implements CarOutService {

    @Autowired
    private ParkRecordClient parkRecordClient;

    @Autowired
    private MerchantPayForService merchantPayForService;

    @Autowired
    private MerchantService merchantService;

    @Autowired
    private ParkLotGateCache parkLotGateCache;

    @Autowired
    private ParkPaymentClient parkPaymentClient;

    @Override
    public void handleParkRecord(Partner partner, CarOutRequest carOutRequest, ParkRecord parkRecord) {
        try {
            int orderId = carOutRequest.getOrderId();
            String carNumber = carOutRequest.getCarNumber();
            LocalDateTime outTime = LocalDateTime.parse(carOutRequest.getOutTime());
            Integer parkLotId = carOutRequest.getParkLotId();
            String payType = carOutRequest.getPayType();
            String breaksAmount = carOutRequest.getBreaksAmount();
            String realCharge = carOutRequest.getRealCharge();
            if ((payType.equals("现金")) && (!breaksAmount.equals("0")) && (realCharge.equals("0"))) {
                log.info("停车场人工删除的记录:" + carOutRequest);
                parkRecordClient.deleteRecord(parkRecord);
            } else {
                String bizUuid = parkRecord.getBizUuid();
                String posNumber = parkRecord.getPosNumber();
                //根据biz_uuid更新车辆出入记录数据表
                LocalDateTime parkTime = parkRecord.getParkTime();
                long parkDuration = calcSecondsDis(parkTime, outTime);
                //判断是否应该更改支付状态
                int iPayStatus = parkRecord.getArrearStatus();
                //不管是否缴费，下面的信息一定会Update
                parkRecord.setLeavTime(outTime);
                parkRecord.setLeavUpdateTime(outTime);
                parkRecord.setParkingTimeLength(parkDuration);
                if (iPayStatus != 11) { // 11为已支付
                    //是否已有代付
                    int amountPaidFor = 0;
                    MerchantPayFor merchantPayFor = merchantPayForService.selectByParkRecordIdAndUuid(bizUuid, parkRecord.getId());
                    if (merchantPayFor != null) {
                        amountPaidFor = merchantPayFor.getPayForAmount();  // 已经有代付金额, 不为0
                    }
                    //新能源车
                    if (carNumber.length() > 7) {
                        if (parkDuration < 3600) {
                            //1小时内免费，直接出场，支付状态更新为已支付
                            parkRecord.setArrearStatus(11);
                            parkRecord.setFeeAmount(0);
                            parkRecord.setDueAmount(0);
                            parkRecord.setArrearAmount(0);
                            //发送开闸指令(新能源车1小时内)
                            /*此处需要调用serverGL的命令下发指令：HandleOpenGate*/
                            //OpenGateOrder(strCarNumber,strParklotId,strGateOutId,strGateOutName,strOrderId,strPosNum);
                            //Log.info("========新能源车未满一小时直接出场。车牌号：" + strCarNumber + "======");
                        } else {
                            //新能源车，1小时外收费
                            int totalAmount = 0;
                            if (amountPaidFor == 0) { // 没有代付金额，直接计算费用
                                totalAmount = calNew(true, parkTime, outTime);
                                parkRecord.setFeeAmount(totalAmount);
                                parkRecord.setDueAmount(totalAmount);
                                parkRecord.setArrearAmount(totalAmount);
                                parkRecord.setArrearStatus(21); // 21为未支付
                            } else {
                                Merchant merchant = merchantService.selectById(merchantPayFor.getMerchantId());
                                int iAttainParkLength = merchant.getParkLength();
                                totalAmount = calNewHavePayFor(true, parkTime, outTime, amountPaidFor, iAttainParkLength);
                                if (totalAmount == 0) { // 代付金额足够，支付状态更新为已支付
                                    iPayStatus = 11;
                                } else {
                                    iPayStatus = 21;
                                }
                                parkRecord.setFeeAmount(totalAmount + amountPaidFor);
                                parkRecord.setDueAmount(totalAmount + amountPaidFor);
                                parkRecord.setArrearAmount(totalAmount);
                                parkRecord.setArrearStatus(iPayStatus);
                            }
                        }
                    }
                    //非新能源车
                    else {
                        if (parkDuration < 1800) {
                            //半小时内免费，直接出场，支付状态更新为已支付
                            parkRecord.setArrearStatus(11);
                            parkRecord.setFeeAmount(0);
                            parkRecord.setDueAmount(0);
                            parkRecord.setArrearAmount(0);
                        } else {
                            //半小时外收费
                            int totalAmount = 0;
                            if (amountPaidFor == 0) {
                                totalAmount = calNew(false, parkTime, outTime);
                                parkRecord.setFeeAmount(totalAmount);
                                parkRecord.setDueAmount(totalAmount);
                                parkRecord.setArrearAmount(totalAmount);
                                parkRecord.setArrearStatus(21);
                            } else {
                                Merchant merchant = merchantService.selectById(merchantPayFor.getMerchantId());
                                int iAttainParkLength = merchant.getParkLength();
                                totalAmount = calNewHavePayFor(true, parkTime, outTime, amountPaidFor, iAttainParkLength);
                                if (totalAmount == 0) iPayStatus = 11;
                                else iPayStatus = 21;
                                parkRecord.setFeeAmount(totalAmount + amountPaidFor);
                                parkRecord.setDueAmount(totalAmount + amountPaidFor);
                                parkRecord.setArrearAmount(totalAmount);
                                parkRecord.setArrearStatus(iPayStatus);
                            }
                        }
                    }
                }
                parkRecordClient.UpdateParkRecord(parkRecord);
            }
        } catch (Exception exc) {
            log.info(exc.toString());
        }
    }

    @Override
    public void handleUnconsciousPay(CarOutRequest request, Partner partner) {
        try {
            ParkLotGate parkLotGate = new ParkLotGate();
            parkLotGate.setId(38);
            parkLotGate.setParkLotId(34);
            parkLotGate.setGateId(2);
            parkLotGate.setRemark(request.getCarNumber());
            parkLotGateCache.saveParkLotGate(parkLotGate); // 存入redis

            String carNumber = request.getCarNumber();
            Integer parkLotId = request.getParkLotId();

            ParkRecord parkRecord = parkRecordClient.selectParkRecordByCarNumber(partner.getId(), parkLotId, carNumber);
            if (parkRecord != null) {
                String bizUuid = parkRecord.getBizUuid();
                //引入逻辑判断，看到底采用建行无感还是ETC
                int unconsciousType = 0;
                if (unconsciousType == 0) {
                    //Etc无感支付处理
                    UnconsciousPayRequest unconsciousPayRequest = new UnconsciousPayRequest();
                    unconsciousPayRequest.setParkLotId(parkLotId);
                    unconsciousPayRequest.setBizUuid(bizUuid);
                    unconsciousPayRequest.setCarNumber(carNumber);
                    unconsciousPayRequest.setInOutType("out");
                    parkPaymentClient.ccbUnconsciousPay(unconsciousPayRequest);
                } else if (unconsciousType == 1) {
                    //建行无感支付处理
                    UnconsciousPayRequest unconsciousPayRequest = new UnconsciousPayRequest();
                    unconsciousPayRequest.setParkLotId(parkLotId);
                    unconsciousPayRequest.setBizUuid(bizUuid);
                    unconsciousPayRequest.setCarNumber(carNumber);
                    unconsciousPayRequest.setInOutType("out");
                    parkPaymentClient.etcUnconsciousPay(unconsciousPayRequest);
                }
            }
        } catch (Exception exc) {
            log.info(exc.toString());
        }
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

    // 计算费用
    private int calNew(boolean newEnergyCar, LocalDateTime parkTime, LocalDateTime outTime) {
        int dayAmount = 0;
        int hourAmount = 0;
        long parkDuration = outTime.toEpochSecond(ZoneOffset.of("+8")) - parkTime.toEpochSecond(ZoneOffset.of("+8"));

        //计算总共停了多少天（向下取整）
        int day = (int) Math.floor(parkDuration / (24 * 60 * 60 * 1000));
        //先计算整24小时的费用（每24小时最多收费18元）
        if (day > 0) {
            dayAmount = dayAmount + day * 1800;
            parkDuration = parkDuration - day * 24 * 60 * 60 * 1000;
        }
        //剩下的时间若小于30分钟，则返回
        if (parkDuration < 30 * 60 * 1000) return dayAmount;
        //剩下的时间若大于30分钟，则减免30分钟
        parkDuration = parkDuration - 30 * 60 * 1000;
        //新能源再减免30分钟
        if (newEnergyCar) parkDuration = parkDuration - 30 * 60 * 1000;
        if (parkDuration <= 0) return dayAmount;
        //计算剩下的时间，按小时（向上取整）
        double dHour = (double) ((60 * 60 * 1000));
        int hour = (int) Math.ceil(parkDuration / dHour);
        //两小时内收费5元
        if (hour <= 2) return dayAmount + 500;
        //两小时以外，时间减去两小时，费用加上5元
        hour = hour - 2;
        hourAmount = 500 + hour * 100;
        //24小时内最多收费18元
        if (hourAmount > 1800) hourAmount = 1800;

        return dayAmount + hourAmount;
    }

    // 计算费用（有代付金额）
    private int calNewHavePayFor(boolean newEnergyCar, LocalDateTime parkTime, LocalDateTime outTime, int payForAmount, int payForLength) {
        int dayAmount = 0;
        int hourAmount = 0;
        long parkDuration = outTime.toEpochSecond(ZoneOffset.of("+8")) - parkTime.toEpochSecond(ZoneOffset.of("+8"));
        //计算总共停了多少天（向下取整）
        int day = (int) Math.floor(parkDuration / (24 * 60 * 60 * 1000));
        //先计算整24小时的费用（每24小时最多收费18元）
        if (day > 0) {
            dayAmount = dayAmount + day * 1800 - payForAmount;
            parkDuration = parkDuration - day * 24 * 60 * 60 * 1000;
            //剩下的时间若小于30分钟，则返回
            if (parkDuration < 30 * 60 * 1000) return dayAmount;
            //剩下的时间若大于30分钟，则减免30分钟
            parkDuration = parkDuration - 30 * 60 * 1000;
            //新能源再减免30分钟
            if (newEnergyCar) parkDuration = parkDuration - 30 * 60 * 1000;
            if (parkDuration <= 0) return dayAmount;
            //计算剩下的时间，按小时（向上取整）
            double dHour = (double) ((60 * 60 * 1000));
            int hour = (int) Math.ceil(parkDuration / dHour);
            //两小时内收费5元
            if (hour <= 2) return dayAmount + 500;
            //两小时以外，时间减去两小时，费用加上5元
            hour = hour - 2;
            hourAmount = 500 + hour * 100;
            //24小时内最多收费18元
            if (hourAmount > 1800) hourAmount = 1800;
        } else {
            //计算剩下的时间，按小时（向上取整）
            double dHour = (double) ((60 * 60 * 1000));
            int hour = (int) Math.ceil(parkDuration / dHour);
            //代付时长内已有人代付
            if (hour <= (payForLength / 60)) return 0;
            //代付时长以外，每小时1块钱
            hour = hour - (payForLength / 60);
            hourAmount = hour * 100;
            //24小时内最多收费18元
            if (hourAmount > 1800) hourAmount = 1800;
        }

        return dayAmount + hourAmount;
    }

}
