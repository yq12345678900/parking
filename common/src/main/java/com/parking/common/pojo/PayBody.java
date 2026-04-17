package com.parking.common.pojo;

import lombok.Data;

@Data
public class PayBody {
    private String MERCHANTID;		//商户号
    private String POSID;			//柜台号
    private String BRANCHID;		//分行号
    private String ccbParam;		//加密串
}
