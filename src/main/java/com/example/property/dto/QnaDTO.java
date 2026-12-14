package com.example.property.dto;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class QnaDTO {

		private int qnaId; //문의 번호 
		private String qnaUser; //작성자 이름 
		private String qnaPhone; // 작성자 전화번호 
		private String qnaTitle; //문의 제목 
		private String qnaContent; //문의 내용 
		private String qnaSecret; //비밀글 여부 
		private String qnaAgree; //정보 수집 동의 여부 
		private Date qnaDate; // 등록일 
		private int propertyId;//매물 번호 
		private String qnaAnswer;   // QNA_ANSWER ('Y' / 'N')
		
}
