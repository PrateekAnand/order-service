package com.javaexpress.feignclients;

import java.util.List;

import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;


import com.javaexpress.dto.CartItemResponseDTO;

@FeignClient(name="cart-service",path="/api/cart")
@LoadBalancerClient
public interface CartFeignClient {

	@GetMapping("/{userId}")
	public List<CartItemResponseDTO> getCartByUserId(@PathVariable Long userId);
	
	@DeleteMapping("/clear/{userId}")
	public void clearUserCart(@PathVariable Long userId);
	
}
