package com.parking.common.dao;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.parking.common.pojo.Merchant;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface MerchantDao extends BaseMapper<Merchant> {

}
