package com.parking.common.service;

import com.parking.common.pojo.DatabaseCityRl;

// 城市数据库
public interface DatabaseCityRlService {
    DatabaseCityRl selectByCityId(Integer id);
}
