package com.example.property.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.example.property.dto.QnaCommentDTO;
import com.example.property.dto.QnaDTO;

@Mapper
public interface QnaMapper {
	
	//문의 목록 (최신순)
	List<QnaDTO> selectQnaList(@Param("offset")int offset,
								@Param("size") int size);

	//문의 갯수 
	int selectQnaTotal();
	
	//문의 등록 
	void insertQna (QnaDTO qnaDTO);
	
	//문의- 댓글 목록 (대댓)
	List<QnaCommentDTO> selectCommentList(@Param("qnaId")int qnaId);
	
	// 문의  상세? 조회 (수정 /삭제용)
	QnaDTO selectQna(@Param("qnaId") int qnaId);
	
	// 문의 댓글 등록 	
	void insertComment(QnaCommentDTO commentDTO);
	
	// 답변 완료 표시 
	void updateAnswer(@Param("qnaId")int qnaId);
	
	// 문의 수정 
	void updateQna(QnaDTO qnaDTO);
	
	// 문의 삭제 
	void deleteQna(@Param("qnaId")int qnaId);
	
	// 댓글 조회 
	QnaCommentDTO selectQnaComment(@Param("commentId")int commentId);
	
	// 댓글 수정 
	void updateComment (QnaCommentDTO qnaCommentDTO);
	
	// 댓글 삭제 
	void deleteComment(@Param("commentId")int commentId);
}
