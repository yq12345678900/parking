package com.parking.common.constants;

public class ParkRecordConstant
{
    public static final int ARREAR_STATUS_COMPLETE = 11;
    public static final int ARREAR_STATUS_UNCOMPLETE = 21;
    public static final int ARREAR_STATUS_SUPPLIED = 31;
    public static final int ARREAR_STATUS_CANCLE = 41;

    public static final String getArrearStatusName(int arrearStatus) {
        switch (arrearStatus) {

            case 11:
                return "完成";
            case 21:
                return "未完成";
            case 31:
                return "已补缴";
            case 41:
                return "销账";
        }
        return "未知（" + arrearStatus + "）";
    }
}

