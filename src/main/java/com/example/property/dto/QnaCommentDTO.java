package com.example.property.dto;

import java.util.Date;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class QnaCommentDTO {
	private int commentId; //댓글 번호 
	private String commentUserType; //관리자/사용자 타입 
	private String commentContent; //댓글내용 
	private Date commentDate; // 작성일
	private int qnaId; // 문의번호 
	
	//-----------------------
	private String commentDeleted; //삭제 여부 
	
}
