package com.javaexpress.mapper;

import org.mapstruct.Mapper;

import com.javaexpress.dto.OrderResponseDTO;
import com.javaexpress.models.Order;
import org.mapstruct.Mapping;

@Mapper(componentModel = "Spring")
public interface IOrderMapper {
	
	
	OrderResponseDTO toResponseDTO(Order order);

}
