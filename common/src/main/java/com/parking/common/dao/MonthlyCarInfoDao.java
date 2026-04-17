package com.parking.common.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.parking.common.pojo.MonthlyCarInfo;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MonthlyCarInfoDao extends BaseMapper<MonthlyCarInfo> {
}
