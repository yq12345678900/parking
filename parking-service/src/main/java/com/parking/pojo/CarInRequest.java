package com.parking.pojo;

import lombok.Data;

@Data
public class CarInRequest {
    private Integer parkLotId; // 停车场id
    private String carNumber; // 车牌号
    private String inTime; // 进入时间
    private String orderId; // 订单id 停车场设备传递过来的唯一标识
}
