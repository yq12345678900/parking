package com.parking.common.constants;

import com.parking.common.exception.BusinessException;

public class ParkingConstant
{
    public static final String NONE_PLATE_CAR_NUMBER = "000000";
    public static final int ENTITY_STATUS_ENABLED = 1;
    public static final int ENTITY_STATUS_DISABLED = -1;
    public static final String PAY_MODE_ZHIFUBAO = "008";
    public static final String PAY_MODE_WEIXIN = "007";
    public static final int ACCIDENTACCOUNTHANDLE_STATUS_HANDLING = 11;
    public static final int ACCIDENTACCOUNTHANDLE_STATUS_HANDLED = 21;
    public static final int ACCIDENT_ACCOUNT_TYPE_GRAB = 11;
    public static final int ACCIDENT_ACCOUNT_TYPE_DAMAGE = 21;

    public static String getEntityStatusText(Integer entityStatus) {
        switch (entityStatus.intValue()) {
            case 1:
                return "启用";
            case -1:
                return "禁用";
        }
        return "未知（" + entityStatus + "）";
    }

    public static String getMonthlyCarStatusText(int status) {
        switch (status) {
            case 1:
                return "启用";
            case -1:
                return "撤销";
        }
        return "未知";
    }

    public static String getAccidentAccountHandleStatusText(int status) {
        switch (status) {
            case 11:
                return "处理中";
            case 21:
                return "已处理";
        }
        return "未知";
    }

    public static String getAccidentAccountTypeText(int status) {
        switch (status) {
            case 11:
                return "抢盗";
            case 21:
                return "车损";
        }
        return "未知";
    }

    public static final Integer ENTITY_SYNC_STATUS_UNSYNC = Integer.valueOf(-1);

    public static final Integer ENTITY_SUNC_STATUS_SYNCED = Integer.valueOf(1);

    public static final Integer LOCATION_TYPE_NONE = Integer.valueOf(-1);

    public static final Integer LOCATION_TYPE_GPS = Integer.valueOf(11);

    public static final Integer LOCATION_TYPE_WIFI = Integer.valueOf(21);

    public static final Integer LOCATION_TYPE_CELL = Integer.valueOf(31);

    public static final Integer LOCATION_TYPE_MISC = Integer.valueOf(41);

    public static final Integer CAR_TYPE_SMALL = Integer.valueOf(11);

    public static final Integer CAR_TYPE_MIDDLE = Integer.valueOf(21);

    public static final Integer CAR_TYPE_LARG = Integer.valueOf(31);

    public static final String getCarTypeName(Integer carType) {
        if (carType.equals(CAR_TYPE_SMALL))
            return "小型车";
        if (carType.equals(CAR_TYPE_MIDDLE))
            return "中型车";
        if (carType.equals(CAR_TYPE_LARG)) {
            return "大型车";
        }
        return "未知（" + carType + "）";
    }

    public static final int PAYMENT_TYPE_PARK_PAYMENT = 11;

    public static final int PAYMENT_TYPE_LEAV_PAYMENT = 21;

    public static final int PAYMENT_TYPE_SUPPLY_PAYMENT = 31;

    public static final int PAYMENT_TYPE_SELF_SERVICE_PAYMENT = 41;

    public static final int BUSINESS_TYPE_PARK = 11;

    public static final int BUSINESS_TYPE_LEAV = 21;

    public static final int BUSINESS_TYPE_SUPPLY = 31;

    public static final int BUSINESS_TYPE_PARKINFO_UPDATE = 41;

    public static final int ACTION_TYPE_PARK_NORMAL = 1111;

    public static final int ACTION_TYPE_PARK_MONTHLY = 1121;

    public static final int ACTION_TYPE_PARK_SPECIAL = 1131;

    public static final int ACTION_TYPE_PARK_NEV = 1141;
    public static final int ACTION_TYPE_LEAV_FREE = 2111;
    public static final int ACTION_TYPE_LEAV_PAYMENT = 2121;
    public static final int ACTION_TYPE_LEAV_UNPAY = 2131;
    public static final int ACTION_TYPE_LEAV_REFUSE = 2141;
    public static final int ACTION_TYPE_LEAV_PARTPAY = 2151;
    public static final int ACTION_TYPE_SUPPLY = 3111;
    public static final int ACTION_TYPE_PARKINFO_UPDATE = 4111;
    public static final int FEE_DISCOUNT_TYPE_NONE = 0;
    public static final int FEE_DISCOUNT_TYPE_SPECIAL = 11;
    public static final int FEE_DISCOUNT_TYPE_ENGRY = 21;
    public static final int FEE_DISCOUNT_TYPE_DISABILITY = 31;
    public static final int CAR_PLATE_COLOR_BLUE = 11;
    public static final int CAR_PLATE_COLOR_YELLOW = 21;
    public static final int CAR_PLATE_COLOR_BLACK = 31;
    public static final int CAR_PLATE_COLOR_WHITE = 41;
    public static final int CAR_PLATE_COLOR_GREEN = 51;
    public static final String CAR_PLATE_COLOR_BLUE_STR = "蓝牌";
    public static final String CAR_PLATE_COLOR_YELLOW_STR = "黄牌";
    public static final String CAR_PLATE_COLOR_BLACK_STR = "黑牌";
    public static final String CAR_PLATE_COLOR_WHITE_STR = "白牌";
    public static final String CAR_PLATE_COLOR_GREEN_STR = "绿牌";

    public static void assertValidBusinessType(int businessType) {
        if (businessType != 11 && businessType != 21 && businessType != 31 && businessType != 41) {
            throw new BusinessException("业务类型（BUSINESS_TYPE = " + businessType + "）不合法");
        }
    }

    public static final String getBusinessTypeName(Integer businessType) {
        switch (businessType.intValue()) {
            case 11:
                return "停车";
            case 21:
                return "取车";
            case 31:
                return "补缴费";
        }
        return "未知（" + businessType + "）";
    }

    public static final String getActionTypeName(Integer actionType) {
        switch (actionType.intValue()) {
            case 1111:
                return "普通停车";
            case 1121:
                return "包月停车";
            case 1131:
                return "特殊停车";
            case 1141:
                return "新能源车";
            case 2111:
                return "免费";
            case 2121:
                return "付费（足额支付）";
            case 2131:
                return "未付费";
            case 2141:
                return "拒付费";
            case 2151:
                return "部分支付";
            case 3111:
                return "补缴费";
        }
        return "未知（" + actionType + "）";
    }

    public static final String getFeeDiscountTypeName(Integer feeDiscountType) {
        switch (feeDiscountType.intValue()) {
            case 0:
                return "无减免";
            case 11:
                return "特殊车减免";
            case 21:
                return "新能源车减免";
            case 31:
                return "残疾人车减免";
        }
        return "未知（" + feeDiscountType + "）";
    }

    public static final Integer PUSH_TYPE_JIGUANG = Integer.valueOf(21);

    public static final Integer PUSH_TYPE_BAIDU = Integer.valueOf(11);

    public static final String getCarPlateColor(int carPlateColor) {
        switch (carPlateColor) {
            case 11:
                return "蓝牌";
            case 21:
                return "黄牌";
            case 31:
                return "黑牌";
            case 41:
                return "白牌";
            case 51:
                return "绿牌";
        }
        return "未知（" + carPlateColor + "）";
    }
}

