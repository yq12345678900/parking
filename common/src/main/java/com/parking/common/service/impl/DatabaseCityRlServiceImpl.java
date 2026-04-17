package com.parking.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.parking.common.cache.DatabaseCityRlCache;
import com.parking.common.dao.DatabaseCityRlDao;
import com.parking.common.pojo.DatabaseCityRl;
import com.parking.common.pojo.DatabaseCityRl;
import com.parking.common.pojo.DatabaseCityRl;
import com.parking.common.service.DatabaseCityRlService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class DatabaseCityRlServiceImpl implements DatabaseCityRlService {

    @Autowired
    private DatabaseCityRlCache databaseCityRlCache;

    @Autowired
    private DatabaseCityRlDao databaseCityRlDao;

    @Override
    public DatabaseCityRl selectByCityId(Integer id) {
        // 在缓存中查询
        boolean flag = databaseCityRlCache.hasDatabaseCityRl(id);
        // 判断缓存中是否存在，如不存在则在数据库中查询再存入缓存中
        if (!flag) {
            LambdaQueryWrapper<DatabaseCityRl> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(DatabaseCityRl::getId, id);
            DatabaseCityRl databaseCityRl = databaseCityRlDao.selectOne(queryWrapper);
            databaseCityRlCache.saveDatabaseCityRl(databaseCityRl);
            return databaseCityRl;
        }
        return databaseCityRlCache.getDatabaseCityRl(id);
    }
}
