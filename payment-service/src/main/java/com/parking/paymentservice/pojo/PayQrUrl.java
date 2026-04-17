package com.parking.paymentservice.pojo;

import lombok.Data;

@Data
public class PayQrUrl {
    private String SUCCESS;
    private String PAYURL;
    private String QRURL;
}
