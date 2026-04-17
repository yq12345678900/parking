package com.parking.common.constants;


public class PayConstants
{
    /**
     * 建行扫码支付Url
     */
    public static final String strCcbQrCodePayUrl = "https://ibsbjstar.ccb.com.cn/CCBIS/ccbMain";

    /**
     * 建行无感支付Url
     */
    public static final String strCcbUnconsciousPayUrl = "https://ibsbjstar.ccb.com.cn/CCBIS/B2CMainPlat_00_BEPAY";

    //Etc支付Url，正式地址（通行宝）
    //public static final String strEtcUnconsciousPayUrl = "https://etcpay.jstxb.com/api/business/entranceHttp.do";
    //Etc支付Url，测试地址（通行宝）
    //public static final String strEtcUnconsciousPayUrl = "http://121.5.226.148:8081/api/business/entranceHttp.do";

    //Etc支付Url，正式地址（万集）
    public static final String strEtcUnconsciousPayUrl = "http://192.168.37.23:4000/box/services";
    //Etc支付Url，测试地址（万集）
    //public static final String strEtcUnconsciousPayUrl = "http://open.changtong365.net/openapi/etc/v1/services?test=1";

    /**
     * 城管局商户号
     */
    public static final String strMerID = "105000075232363";

    /**
     * 分行代码
     */
    public static final String strBranchID="320000000";

    /**
     * 币种：01代表人民币
     */
    public static final String strCurCode="01";

    /**
     * 返回类型：3代表返回聚合扫码JSON格式（二维码信息串）
     */
    public static final String strReturnType="3";

    /**
     * 交易码：固定为530550
     */
    public static final String strTxCode="530550";
}

