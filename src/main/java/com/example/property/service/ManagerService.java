package com.example.property.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.property.dto.ManagerDTO;
import com.example.property.mapper.ManagerMapper;

@Service
public class ManagerService {
	@Autowired
	private ManagerMapper managerMapper;
	
	//로그인 
	public ManagerDTO login(String loginId, String pwd) {
		return managerMapper.loginManager(loginId,pwd);
	}
}
