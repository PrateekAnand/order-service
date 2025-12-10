package com.javaexpress.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.javaexpress.dto.OrderResponseDTO;
import com.javaexpress.dto.PlaceOrderRequestDTO;
import com.javaexpress.service.IOrderService;

import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/orders")
@Slf4j
public class OrderController {

	@Autowired
	private IOrderService orderService;

	@PostMapping
	public OrderResponseDTO placeOrder(@RequestBody PlaceOrderRequestDTO request) {
		log.info("OrderController :: placeOrder {}", request.getUserId());
		return orderService.placeOrder(request);
	}

	@PutMapping("/{orderId}/status/{status}")
	public void updateOrderStatus(@PathVariable Long orderId, @PathVariable String status) {
		log.info("OrderController :: updateOrderStatus for {} {}", orderId, status);
		orderService.updateOrderStatus(orderId, status);
	}
	
	@GetMapping("/{orderId}")
	public OrderResponseDTO getOrder(@PathVariable Long orderId) {
		log.info("OrderController :: getOrder for {} {}", orderId);

		return orderService.getOrderById(orderId);
	}
	
	@GetMapping("/validate/{orderId}")
	public boolean validateOrder(@PathVariable Long orderId) {
		log.info("OrderController :: validateOrder for {} {}", orderId);

		return orderService.validateOrderById(orderId);
	}
}
