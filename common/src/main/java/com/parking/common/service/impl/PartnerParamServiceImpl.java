package com.parking.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.common.cache.ParamDefineCache;
import com.parking.common.dao.ParamDefineDao;
import com.parking.common.dao.PartnerParamDao;
import com.parking.common.pojo.ParamDefine;
import com.parking.common.pojo.Partner;
import com.parking.common.pojo.PartnerParam;
import com.parking.common.service.PartnerParamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PartnerParamServiceImpl implements PartnerParamService {

    @Autowired
    private ParamDefineDao paramDefineDao;

    @Autowired
    private PartnerParamDao partnerParamDao;

    @Autowired
    private ParamDefineCache paramDefineCache;

    @Override
    public String selectQRCodePayTimeOut(Integer partnerId) {
        //在缓存中查询
        ParamDefine paramDefine = paramDefineCache.getParamDefine(partnerId);
        // 判断缓存中是否存在，如不存在则在数据库中查询再存入缓存中
        if (paramDefine == null) {
            // 查询参数定义表，获取参数ID
            LambdaQueryWrapper<ParamDefine> paramDefineWrapper = new LambdaQueryWrapper<>();
            paramDefineWrapper.eq(ParamDefine::getCode, "payment_qrcode_pay_timeout_minutes");
            paramDefine = paramDefineDao.selectOne(paramDefineWrapper);
            paramDefineCache.saveParamDefine(paramDefine);
        }
        Integer paramId = paramDefine.getId();
        // 查询运营单位参数表，获取该paramId的参数值
        LambdaQueryWrapper<PartnerParam> partnerParamWrapper = new LambdaQueryWrapper<>();
        partnerParamWrapper.eq(PartnerParam::getPartnerId, partnerId).eq(PartnerParam::getParamId, paramId);
        PartnerParam partnerParam = partnerParamDao.selectOne(partnerParamWrapper);
        String paramValue = partnerParam.getParamValue();
        if (paramValue == null || paramValue.isEmpty()) {
            return "5"; // 默认超时时间为5分钟
        }
        return paramValue;
    }

    @Override
    public String selectQRCodeLeaveTimeOut(Integer partnerId) {
        //在缓存中查询
        ParamDefine paramDefine = paramDefineCache.getParamDefine(partnerId);
        // 判断缓存中是否存在，如不存在则在数据库中查询再存入缓存中
        if (paramDefine == null) {
            // 查询参数定义表，获取参数ID
            LambdaQueryWrapper<ParamDefine> paramDefineWrapper = new LambdaQueryWrapper<>();
            paramDefineWrapper.eq(ParamDefine::getCode, "payment_qrcode_postpay_exit_grace_minutes");
            paramDefine = paramDefineDao.selectOne(paramDefineWrapper);
            paramDefineCache.saveParamDefine(paramDefine);
        }
        Integer paramId = paramDefine.getId();
        // 查询运营单位参数表，获取该paramId的参数值
        LambdaQueryWrapper<PartnerParam> partnerParamWrapper = new LambdaQueryWrapper<>();
        partnerParamWrapper.eq(PartnerParam::getPartnerId, partnerId).eq(PartnerParam::getParamId, paramId);
        PartnerParam partnerParam = partnerParamDao.selectOne(partnerParamWrapper);
        String paramValue = partnerParam.getParamValue();
        if (paramValue == null || paramValue.isEmpty()) {
            return "15"; // 默认超时时间为15分钟
        }
        return paramValue;
    }
}
