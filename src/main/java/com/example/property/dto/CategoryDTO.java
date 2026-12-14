package com.example.property.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class CategoryDTO {
	private int categoryId; //거래 유형 번호 
	private String categoryName; //거래 유형 이름
}
