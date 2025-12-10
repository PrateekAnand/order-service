package com.javaexpress.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.javaexpress.dto.CartItemResponseDTO;
import com.javaexpress.dto.OrderItemResponseDTO;
import com.javaexpress.dto.OrderResponseDTO;
import com.javaexpress.dto.PlaceOrderRequestDTO;
import com.javaexpress.dto.ProductResponseDto;
import com.javaexpress.dto.UserDto;
import com.javaexpress.exceptions.ResourceNotFoundException;
import com.javaexpress.feignclients.CartFeignClient;
import com.javaexpress.feignclients.ProductFeignClient;
import com.javaexpress.feignclients.UserFeignClient;
import com.javaexpress.mapper.IOrderMapper;
import com.javaexpress.models.Order;
import com.javaexpress.models.OrderItem;
import com.javaexpress.repository.OrderRepository;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class OrderServiceImpl implements IOrderService {

	@Autowired
	private OrderRepository orderRepository;
	
	@Autowired
	private UserFeignClient userFeignClient;
	
	@Autowired
	private ProductFeignClient productFeignClient;
	
	@Autowired
	private CartFeignClient cartFeignClient;
	
	@Autowired
	private IOrderMapper orderMapper;
	
	@Override
	public OrderResponseDTO placeOrder(PlaceOrderRequestDTO request) {
		log.info("OrderServiceImpl :: placeOrder for {} {}", request.getUserId());

		UserDto userDto = validateUser(request.getUserId());
		
		if(userDto == null) {
			throw new ResourceNotFoundException("User not Found in DB");
		}
		
		List<CartItemResponseDTO> cartItems = fetchCartItems(request.getUserId());
		if(cartItems == null || cartItems.isEmpty()) {
			throw new ResourceNotFoundException("Cart is Empty");
		}
		
		BigDecimal totalPrice = calculateTotalPrice(cartItems);
		
		List<OrderItem> orderItems = buildOrderItems(cartItems);
		
		Order order = createOrder(request, totalPrice, orderItems);
		
		Order dbOrder = orderRepository.save(order);
		
		cartFeignClient.clearUserCart(request.getUserId());
		
		return mapToOrderResponse(dbOrder,userDto);
	}


	private OrderResponseDTO mapToOrderResponse(Order dbOrder, UserDto userDto) {
		log.info("OrderResponseDTO returning API Response");
		OrderResponseDTO dto = new OrderResponseDTO();
		BeanUtils.copyProperties(dbOrder, dto,"items"); // Exclusde items to map manually
		dto.setOrderId(dbOrder.getId());
		dto.setUserDto(userDto);
		
		List<OrderItemResponseDTO> orderItemsResponse = dbOrder.getItems().stream().map(item -> {
			OrderItemResponseDTO itemDto = new OrderItemResponseDTO();
			BeanUtils.copyProperties(item, itemDto);
			return itemDto;
		}).collect(Collectors.toList());
		
		dto.setItems(orderItemsResponse);
		return dto;
	}


	private Order createOrder(PlaceOrderRequestDTO request, BigDecimal totalPrice, List<OrderItem> orderItems) {
		log.info("OrderServiceImpl :: createOrder for {} {} {}", request.getUserId(), totalPrice, orderItems);
		Order order = new Order();
		order.setUserId(request.getUserId());
		order.setTotalPrice(totalPrice);
		order.setStatus("PLACED");
		
		for(OrderItem item : orderItems) {
			item.setOrder(order);
		}
		
		order.setItems(orderItems);
		return order;
	}


	private List<OrderItem> buildOrderItems(List<CartItemResponseDTO> cartItems) {
		log.info("OrderServiceImpl :: buildOrderItems for {}", cartItems);

		List<OrderItem> orderItems = new ArrayList<>();
		
		for(CartItemResponseDTO item : cartItems) {
			ProductResponseDto product = productFeignClient.getProduct(item.getProductId());
			OrderItem orderItem = new OrderItem();
			orderItem.setProductId(item.getProductId());
			orderItem.setQuantity(item.getQuantity());
			orderItem.setPrice(product.getPrice());
			orderItems.add(orderItem);
		}
		return orderItems;
		
	}

	private BigDecimal calculateTotalPrice(List<CartItemResponseDTO> cartItems) {
		log.info("OrderServiceImpl :: calculateTotalPrice for {}", cartItems);

		BigDecimal total = BigDecimal.ZERO;
		
		for(CartItemResponseDTO item :cartItems) {
			ProductResponseDto product = productFeignClient.getProduct(item.getProductId());
			Integer quantity = item.getQuantity(); 
			BigDecimal individualPrice = product.getPrice().multiply(BigDecimal.valueOf(quantity));
			total = total.add(individualPrice);
		}
		return total;
		
	}


	private List<CartItemResponseDTO> fetchCartItems(Long userId) {
		log.info("OrderServiceImpl :: fetchCartItems for {}", userId);

		return cartFeignClient.getCartByUserId(userId);
	}


	private UserDto validateUser(Long userId) {
		log.info("OrderServiceImpl :: validateUser for {}", userId);

		return userFeignClient.fetchUser(userId.intValue());
	}


	@Override
	public void updateOrderStatus(Long orderId, String status) {
		log.info("OrderServiceImpl :: updateOrderStatus for {} {}", orderId, status);

		Optional<Order> opt=orderRepository.findById(orderId);
		if(opt==null)
			throw new ResourceNotFoundException("OrderId is incorrect. Please check");
		Order order=opt.get();
		order.setStatus(status);
		orderRepository.save(order);
		//return true;
	}


	@Override
	public List<OrderResponseDTO> getOrdersByUser(Long userId) {
		log.info("OrderServiceImpl :: getOrdersByUser for {}", userId);

		List<Order> orders=orderRepository.findByUserId(userId);
		UserDto userDto=validateUser(userId);
		
		List<OrderResponseDTO> result=new ArrayList<>();
		for (Order order : orders) {
			result.add(mapToOrderResponse(order, userDto));
		}
		return result; 
	}


	@Override
	public OrderResponseDTO getOrderById(Long orderId) {
		log.info("OrderServiceImpl :: getOrderById for {}", orderId);

		Optional<Order> opt= orderRepository.findById(orderId);
		if(opt.isPresent()) {
			Order order=opt.get();
			UserDto userDto=validateUser(order.getUserId());
			OrderResponseDTO result=orderMapper.toResponseDTO(order);
			result.setUserDto(userDto);
			return result;
		}
		else 
			throw new ResourceNotFoundException("OrderId incorrect. Please Enter a Valid orderId");
	}

	@Override
	public boolean validateOrderById(Long orderId) {
		log.info("OrderServiceImpl :: validateOrderById for {}", orderId);

		Optional<Order> opt= orderRepository.findById(orderId);
		if(opt.isPresent()) {
			return true;
		}
		else {
			return false;
		}
	}
}
