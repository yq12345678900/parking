package com.parking.common.constants;

public class PaymentRecordConstant
{
    public static final int PAYMENT_TYPE_PREPAY = 11;
    public static final int PAYMENT_TYPE_PAYMENT = 21;
    public static final int PAYMENT_TYPE_SUPPLY = 31;
    public static final int PAYMENT_TYPE_SELFSERVICE = 41;
    public static final int PAYMENT_TYPE_REFUND = 51;
    public static final int PAYMENT_STATUS_COMPLETED = 11;
    public static final int PAYMENT_STATUS_UNCOMPLETE = 21;
    public static final int PAYMENT_STATUS_CANCEL = 31;
    public static final int HANDLE_STATUS_UNHANDLE = 11;
    public static final int HANDLE_STATUS_HANDLED = 21;
    public static final int HANDLE_STATUS_ERROR = 31;
    public static final int SETTLE_STATUS_HANDLED = 11;
    public static final int SETTLE_STATUS_UNHANDLED = 0;

    public static final String getPaymentTypeName(int paymentType) {
        switch (paymentType) {
            case 11:
                return "预付费";
            case 21:
                return "后付费";
            case 31:
                return "补缴费";
            case 41:
                return "自助缴费";
            case 51:
                return "退款";
        }
        return "未知（" + paymentType + "）";
    }

    public static final String EXT_PAYMODE_CASH = "11";
    public static final String EXT_PAYMODE_ALIPAY = "21";
    public static final String EXT_PAYMODE_ALIPAY_PAYFORMONTHLY = "22";
    public static final String EXT_PAYMODE_WECHAT = "31";
    public static final String EXT_PAYMODE_WECHAT_ARREAR = "32";
    public static final String EXT_PAYMODE_WECHAT_PAYFOR = "33";
    public static final String EXT_PAYMODE_WECHAT_PAYFORMONTHLY = "34";
    public static final String EXT_PAYMODE_UNIONPAY = "41";
    public static final String EXT_PAYMODE_CCB = "42";
    public static final String EXT_PAYMODE_CCBUNCONSCIOUS = "43";
    public static final String EXT_PAYMODE_APP = "51";
    public static final String EXT_PAYMODE_APP_ARREAR = "52";
    public static final String EXT_PAYMODE_ETC = "61";
    public static final String EXT_PAYMODE_OTHER = "91";

    public static final String getPaymentStatusName(int paymentStatus) {
        switch (paymentStatus) {
            case 11:
                return "完成";
            case 21:
                return "待确认";
            case 31:
                return "取消";
        }
        return "未知（" + paymentStatus + "）";
    }

    public static final String getHandStatusName(int handStatus) {
        switch (handStatus) {
            case 11:
                return "未处理";
            case 21:
                return "已处理";
            case 31:
                return "异常";
        }
        return "未知（" + handStatus + "）";
    }

    public static final Integer PAY_CHANNEL_APPWEINXIN = Integer.valueOf(1111);

    public static final Integer PAY_CHANNEL_APPZHIFUBAO = Integer.valueOf(1112);

    public static final Integer PAY_CHANNEL_SCANWEIXIN = Integer.valueOf(1113);

    public static final Integer PAY_CHANNEL_SCANZHIFUBAO = Integer.valueOf(1114);

    public static final Integer PAY_CHANNEL_OTTH = Integer.valueOf(1115);
}

