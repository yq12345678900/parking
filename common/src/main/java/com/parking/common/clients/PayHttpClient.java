package com.parking.common.clients;

import com.parking.common.constants.PayConstants;
import com.parking.common.pojo.PayBody;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

	/**
	 * 支付HTTP客户端 - Feign版本
	 * 替代原来的 PayHttpClient
	 */
	@FeignClient(name = "payHttpClient", url = PayConstants.strCcbUnconsciousPayUrl)
	public interface PayHttpClient {

		/**
		 * HTTP GET请求
		 * @param url 请求地址
		 * @param code 字符编码
		 * @return 响应内容
		 */
		@GetMapping()
		String httpGet(@RequestParam("url") String url, @RequestParam("code") String code);

		/**
		 * HTTP POST请求
		 * @return 响应内容
		 */
		@PostMapping()
		String httpPost(@RequestBody PayBody payBody);


		/**
		 * HTTP GET请求（默认UTF-8编码）
		 * @param url 请求地址
		 * @return 响应内容
		 */
		@GetMapping()
		String httpGet();

		/**
		 * HTTP POST请求
		 * @return 响应内容
		 */
		@PostMapping()
		String httpPost(Map map);
	}
