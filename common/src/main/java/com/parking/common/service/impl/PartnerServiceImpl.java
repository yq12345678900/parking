package com.parking.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.common.dao.PartnerDao;
import com.parking.common.exception.BusinessException;
import com.parking.common.persistence.MultiDataSourceSelector;
import com.parking.common.pojo.DatabaseCityRl;
import com.parking.common.pojo.Division;
import com.parking.common.pojo.Partner;
import com.parking.common.service.DatabaseCityRlService;
import com.parking.common.service.DivisionService;
import com.parking.common.service.PartnerService;
import com.parking.common.cache.PartnerCache;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PartnerServiceImpl implements PartnerService {

    @Autowired
    private PartnerCache partnerCache;

    @Autowired
    private PartnerDao partnerDao;

    @Autowired
    private DivisionService divisionService;

    @Autowired
    private DatabaseCityRlService databaseCityRlService;

    // 通过代码查询Partner
    @Override
    public Partner selectByCode(String code) {
        if (code == null) {
            return null;
        }
        //在缓存中查询
        Partner partner = partnerCache.getPartner(Integer.valueOf(code));
        // 判断缓存中是否存在，如不存在则在数据库中查询再存入缓存中
        if (partner == null) {
            LambdaQueryWrapper<Partner> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Partner::getCode, code);
            partner = partnerDao.selectOne(queryWrapper);
            partnerCache.savePartner(partner);
        }
        return partner;
    }

    /**
     *   1. 这个系统使用了多数据源架构，根据运营单位（partner）所在的城市来选择不同的数据库
     *   2. 代码硬编码查询 division 表中 id=320981 的城市记录（320981 是江苏省东台市的行政区划代码）
     *   3. 如果数据库中没有这条记录，就会抛出异常
     *   4. 这个检查是在保存 park_record 之前进行的数据源选择
     * @param partnerId
     */
    // 查询数据源
    @Override
    public void selectDataSource(Integer partnerId) {
        // 此partnerId是ParkRecord的字段
        if (partnerId == null) {
            throw new BusinessException("没有指定“partnerId”。");
        }
        // 查询Partner
        Partner partner = getById(partnerId);
        // 判断数据完整性
        if (partner == null) {
            throw new BusinessException("未找到指定的Partner（id=" + partnerId + "）。");
        }
        if (partner.getCityId() == null || partner.getCityId() == 0)
        {
            throw new BusinessException("指定的运营单位（id=" + partner.getId() + "）未选择城市。");
        }
        if (partner.getDistrictId() == null || partner.getDistrictId() == 0)
        {
            throw new BusinessException("指定的运营单位（id=" + partner.getId() + "）未选择地区。");
        }
        // 查询城市部门
        Division cityDivision = divisionService.getDivisionById(320981);
        if (cityDivision == null) {
            throw new BusinessException("指定的运营单位（id=" + partner.getId() + "）选择的地区不存在（cityId = " + partner.getDistrictId() + "）。");
        }
        // 城市部门id查询城市数据库
        DatabaseCityRl databaseCityRl = this.databaseCityRlService.selectByCityId(cityDivision.getId());
        if (databaseCityRl == null) {
            throw new BusinessException("城市“" + cityDivision.getId() + "”没有关联的数据库信息。");
        }
        // 根据城市数据库id设置多数据源选择器
        Integer integer = databaseCityRl.getDatabaseInfoId();
        MultiDataSourceSelector.setDsID(String.valueOf(integer));
    }

    private Partner getById(Integer partnerId) {
        if (partnerId == null) {
            return null;
        }
        // 在缓存中查询
        Partner partner = partnerCache.getPartner(partnerId);
        // 判断缓存中是否存在，如不存在则在数据库中查询再存入缓存中
        if (partner == null) {
            LambdaQueryWrapper<Partner> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Partner::getId, partnerId);
            partner = partnerDao.selectOne(queryWrapper);
            partnerCache.savePartner(partner);
        }
        return partner;
    }

}

