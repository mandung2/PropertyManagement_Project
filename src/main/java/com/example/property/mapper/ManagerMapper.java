package com.example.property.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.property.dto.ManagerDTO;

@Mapper
public interface ManagerMapper {

//	로그인 
	ManagerDTO loginManager(@Param("loginId")String loginId,
							@Param("pwd")String pwd);
}
