package com.example.property.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.property.dto.QnaCommentDTO;
import com.example.property.dto.QnaDTO;
import com.example.property.mapper.QnaMapper;

@Service
public class QnaService {
	@Autowired
	private QnaMapper qnaMapper;
	
	//문의 목록 
	public List<QnaDTO> getQnaList(int offset, int size){
		List<QnaDTO> list = qnaMapper.selectQnaList(offset, size);
		for(QnaDTO qna : list) {
			qna.setComments(qnaMapper.selectCommentList(qna.getQnaId()));
		}
		return list;
	}
	
	
	//문의 전체 개수 
	public int getQnaTotal() {
		return qnaMapper.selectQnaTotal();
	}
	
	//문의 등록 
	public void insertQna(QnaDTO qnaDTO) {
		qnaDTO.setQnaSecret("Y".equals(qnaDTO.getQnaSecret()) ? "Y" : "N");
		qnaDTO.setQnaAgree("Y".equals(qnaDTO.getQnaAgree()) ? "Y" : "N");
		qnaMapper.insertQna(qnaDTO);
	}
	
	//본인확인
	public boolean checkPhone(int qnaId, String qnaPhone) {
		QnaDTO qna = qnaMapper.selectQna(qnaId);
		
		if(qna==null || qnaPhone== null) {
			return false;
		}
		String input = qnaPhone.replace("-", "").trim();
		return input.equals(qna.getQnaPhone().replace("-", "").trim());
	}
	
	// 문의하기 - 댓글 등록 
	@Transactional
	public void insertComment(QnaCommentDTO commentDTO) {
		qnaMapper.insertComment(commentDTO);
		
		//userType = MANAGER/USER
		String userType = commentDTO.getCommentUserType();
		
		int qnaId = commentDTO.getQnaId();
		
		//관리자가 댓글을 달아야---> 답변완료 표시 
		if(userType.equals("MANAGER")) {
			qnaMapper.updateAnswer(qnaId);
		}
	}
	
	//문의 조회 
	public QnaDTO getQna(int qnaId) {
		return qnaMapper.selectQna(qnaId);
	}
	
	//문의 수정 
	public void updateQna(QnaDTO qnaDTO) {
		qnaMapper.updateQna(qnaDTO);
	}
	//문의 삭제 
	public void deleteQna(int qnaId) {
		qnaMapper.deleteQna(qnaId);
	}
	
	//댓글 조회 
	public QnaCommentDTO getComment(int commentId) {
		return qnaMapper.selectQnaComment(commentId);
	}
	// 댓글 수정 
	public void updateComment(QnaCommentDTO commentDTO) {
		qnaMapper.updateComment(commentDTO);
	}
	//댓글 삭제 
	public void deleteComment(int commentId) {
		qnaMapper.deleteComment(commentId);
	}
}
