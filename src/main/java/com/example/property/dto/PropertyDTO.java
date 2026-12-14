package com.example.property.dto;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PropertyDTO {

    private int propertyId; // 매물 번호
    private String propertyTitle; // 매물 제목
    private String propertyAddress; // 매물 주소
    private Double propertySupplyArea; //공급 면적
    private Double propertyExclusiveArea; //전용 면적
    private String propertyDirection; //방향
    private int propertyYearBuilt; //승인연도
    private String propertyContent; //내용
    private Date propertyDate; //등록일
    private int typeId; //거래유형 번호
    private int categoryId; //매물유형 번호
    
    
    private String typeName;   //거래 유형 이름         
    private String categoryName;   // 매물 유형 이름
    
    private String mainPhoto;   // 목록 카드용 대표 사진 파일 이름
    

}