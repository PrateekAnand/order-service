package com.javaexpress.feignclients;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.javaexpress.dto.ProductResponseDto;

@FeignClient(name="product-service", path="/api/products")//, url = "http://localhost:8051")
@LoadBalancerClient
public interface ProductFeignClient {

	@GetMapping("/exists/{productId}")
	public boolean isProductExits(@PathVariable Long productId);
	
	@GetMapping("/{productId}")
	public ProductResponseDto getProduct(@PathVariable Long productId);
	
}
