package com.parking.common.exception;

import com.parking.common.exception.BusinessException;
import com.parking.common.exception.SystemException;
import com.parking.common.api.ApiResponse;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ProjectExceptionAdvice {
    @ExceptionHandler(SystemException.class)
    public ApiResponse<String> doSystemException(SystemException e) {
        // 记录日志
        // 发送消息给运维
        // 发送邮件给开发人员
        return new ApiResponse<>(e.getCode(), e.getMessage(), null);
    }

    @ExceptionHandler(BusinessException.class)
    public ApiResponse<String> doBusinessException(BusinessException e) {
        return new ApiResponse<>(e.getCode(), e.getMessage(), null);
    }

    @ExceptionHandler(Exception.class)
    public ApiResponse<String> doException(Exception e) {
        return new ApiResponse<>(10000, e.getMessage(),"系统繁忙，请稍后再试");
    }
}
