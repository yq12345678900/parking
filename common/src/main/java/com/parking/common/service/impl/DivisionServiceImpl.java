package com.parking.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.common.cache.DivisionCache;
import com.parking.common.dao.DivisionDao;
import com.parking.common.dao.PartnerDao;
import com.parking.common.pojo.Division;
import com.parking.common.pojo.Partner;
import com.parking.common.service.DivisionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DivisionServiceImpl implements DivisionService {

    @Autowired
    private DivisionDao divisionDao;

    @Autowired
    private DivisionCache divisionCache;

    @Override
    public Division getDivisionById(int id) {
        // 在缓存中查询
        boolean flag = divisionCache.hasDivision(id);
        // 判断缓存中是否存在，如不存在则在数据库中查询再存入缓存中
        if (!flag) {
            LambdaQueryWrapper<Division> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Division::getId, id);
            Division division = divisionDao.selectOne(queryWrapper);
            divisionCache.saveDivision(division);
            return division;
        }
        return divisionCache.getDivision(id);
    }
}
