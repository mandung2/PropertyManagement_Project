package com.example.property.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.property.dto.PropertyDTO;
import com.example.property.mapper.PropertyMapper;

@Service
public class PropertyService {
	@Autowired
	private PropertyMapper propertyMapper;
	
	// 목록 조회 
	public List<PropertyDTO> getPropertyList(String keyword, int offset, int size){
		return propertyMapper.selectList(keyword,offset,size);
	}
	
//	상세 조회 
	public PropertyDTO getPropertyById(int propertyId) {
			return propertyMapper.selectDetail(propertyId);
	}
	
//	매물 등록
	public void insertProperty(PropertyDTO propertyDTO) {
		propertyMapper.insertProperty(propertyDTO);
	}
}
