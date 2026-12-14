package com.example.property.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class TradeTypeDTO {
	private int typeId; //거래 유형 번호 
	private String typeName; //거래 유형 이름
}
