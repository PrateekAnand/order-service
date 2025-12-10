package com.javaexpress.service;

import java.util.List;

import com.javaexpress.dto.OrderResponseDTO;
import com.javaexpress.dto.PlaceOrderRequestDTO;

public interface IOrderService {

	OrderResponseDTO placeOrder(PlaceOrderRequestDTO request);
	
	void updateOrderStatus(Long orderId,String status);
	
	List<OrderResponseDTO> getOrdersByUser(Long userId);
	
	OrderResponseDTO getOrderById(Long orderId);    
	
	boolean validateOrderById(Long orderId);
}
