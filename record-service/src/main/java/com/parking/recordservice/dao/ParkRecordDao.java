package com.parking.recordservice.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.parking.common.pojo.ParkRecord;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ParkRecordDao extends BaseMapper<ParkRecord> {
}
