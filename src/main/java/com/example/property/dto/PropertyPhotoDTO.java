package com.example.property.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class PropertyPhotoDTO {

		private int photoId; // 사진 번호
		private String photoName; //사진 이름 
		private int photoNum; //사진 순서
		private int propertyId; //매물 번호 
		

}
