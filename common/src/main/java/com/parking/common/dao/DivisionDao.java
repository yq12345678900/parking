package com.parking.common.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.parking.common.pojo.Division;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DivisionDao extends BaseMapper<Division> {
}
