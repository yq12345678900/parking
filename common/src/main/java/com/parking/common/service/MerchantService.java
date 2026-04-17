package com.parking.common.service;


import com.parking.common.pojo.Merchant;

public interface MerchantService {
    Merchant selectById(int merchantId);
}
