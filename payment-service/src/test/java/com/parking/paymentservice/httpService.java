package com.parking.paymentservice;

import ccb.pay.api.util.CCBPayUtil;
import com.parking.common.clients.PayHttpClient;
import com.parking.common.constants.PayConstants;
import com.parking.common.pojo.PayBody;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Configuration;

@SpringBootTest
@EnableFeignClients(clients = PayHttpClient.class)
@Configuration
public class httpService {

    @Autowired
    private PayHttpClient payHttpClient;

    @Test
    public void get(){
        String s = payHttpClient.httpGet();
        System.out.println(s);
    }

    @Test
    public void post(){

        //需要加密的内容
        StringBuffer tmp = new StringBuffer();
        tmp.append("&TXCODE=");
        tmp.append("WGZF01");									//交易码
        tmp.append("&MERFLAG=");
        tmp.append("1");										//商户类型（1：线上；2：线下）
        tmp.append("&AUTHNO=");
        tmp.append("1");							//车牌号

        String strParam="";
        //进行加密
        CCBPayUtil ccb = new CCBPayUtil();
        try{strParam = ccb.makeCCBParam(tmp.toString(), "1");}catch(Exception exc) {};
        PayBody payBody = new PayBody();
        payBody.setMERCHANTID(PayConstants.strMerID);			//商户号
        payBody.setPOSID("1");					//柜台号
        payBody.setBRANCHID(PayConstants.strBranchID);		    //分行号
        payBody.setCcbParam(strParam);						    //加密串
        String s = payHttpClient.httpPost(payBody);
        System.out.println(s);
    }
}
