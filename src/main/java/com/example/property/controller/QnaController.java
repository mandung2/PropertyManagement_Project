package com.example.property.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.example.property.dto.PropertyDTO;
import com.example.property.dto.QnaCommentDTO;
import com.example.property.dto.QnaDTO;
import com.example.property.service.PropertyService;
import com.example.property.service.QnaService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/property")
public class QnaController {
	@Autowired
	private QnaService qnaService;
	@Autowired
	private PropertyService propertyService;
	
//	문의하기 화면 GET /property/qna?page=1 (&propertyId=12) 
	@GetMapping("/qna")
	public String qna(Model model, HttpSession session,
					 @RequestParam(name="page", defaultValue ="1")int page, 
					 @RequestParam(name = "propertyId", defaultValue = "0") int propertyId) {
		int size = 5;
		int total = qnaService.getQnaTotal();
		int totalPage =Math.max(1, (int)Math.ceil((double)total/size));  
		 // 이상한 페이지 번호가 오면 범위 안으로
	    if (page < 1) page = 1;
	    if (page > totalPage) page = totalPage;
	    
	    int offset = (page - 1) * size;
	    
	    List<QnaDTO> qnaList = qnaService.getQnaList(offset, size);
	    
	    model.addAttribute("qnaList", qnaList);
	    model.addAttribute("total", total);
	    model.addAttribute("page", page);
	    model.addAttribute("totalPage", totalPage);
	    model.addAttribute("propertyId", propertyId);
	    // 본인 확인을 마친 문의 번호들 (5단계에서 세션에 저장할 예정, 지금은 비어 있음)
	    model.addAttribute("verifiedIds", session.getAttribute("verifiedIds"));

	    // 매물 상세에서 들어왔으면 매물 제목 (문의 폼 위 "[매물 제목] 관련 문의")
	    if (propertyId != 0) {
	        PropertyDTO property = propertyService.getPropertyById(propertyId);
	        model.addAttribute("propertyTitle", property != null ? property.getPropertyTitle() : "");
	    }
	    
	    return "qna/qna";
	}
	
//	문의 등록 (AJAX) POST/property/qna/write
	@PostMapping("/qna/write")
	@ResponseBody
	public Map<String, Object> write (@RequestBody QnaDTO qnaDTO){
		
		Map<String, Object> result = new HashMap<>();
		
		// 1) 개인정보 동의 확인
	    if (!"Y".equals(qnaDTO.getQnaAgree())) {
	        result.put("success", false);
	        result.put("message", "개인정보 수집·이용에 동의해 주세요.");
	        return result;
	    }

	    // 2) 등록
	    qnaService.insertQna(qnaDTO);
	    result.put("success", true);
	    return result;
	}
	
	
//	본인확인 (AJAX) POST /property/qna/{qnaId}/check
	@PostMapping("/qna/{qnaId}/check")
	@ResponseBody
	public Map<String, Object> check(@PathVariable("qnaId") int qnaId,
									 @RequestBody QnaDTO qnaDTO,
									 HttpSession session) {

		Map<String, Object> result = new HashMap<>();

		// 1) 전화번호 확인 
		if (!qnaService.checkPhone(qnaId, qnaDTO.getQnaPhone())) {
			result.put("success", false);
			result.put("message", "전화번호가 일치하지 않습니다.");
			return result;
		}

		// 2) 세션에서 목록 꺼내기
		List<Integer> verifiedIds = (List<Integer>) session.getAttribute("verifiedIds");
		if (verifiedIds == null) {
			verifiedIds = new ArrayList<>();
		}


		if (!verifiedIds.contains(qnaId)) {
			verifiedIds.add(qnaId);
		}
		session.setAttribute("verifiedIds", verifiedIds);

		result.put("success", true);
		return result;
	}
	
//	문의 댓글 등록 (AJAX) POST /property/qna/{qnaId}/comment
	@PostMapping("/qna/{qnaId}/comment")
	@ResponseBody
	public Map<String, Object>comment(@PathVariable("qnaId")int qnaId,
									@RequestBody QnaCommentDTO commentDTO, 
									HttpSession session ){
		Map<String, Object>result = new HashMap<>();
		
		//내용 X -> false
		if(commentDTO.getCommentContent()==null || commentDTO.getCommentContent().trim().isEmpty()) {
			result.put("success",false);
			result.put("message", "내용을 입력해주세요.");
			return result;
		}
		
		//관리자 여부 
		Object loginManager = session.getAttribute("loginManager");
		
		// 본인 확인 
		List<Integer>verifiedIds = (List<Integer>)session.getAttribute("verifiedIds");
		boolean verified =false;
		if (verifiedIds != null && verifiedIds.contains(qnaId)) {
			verified = true;
		}
		
		if(loginManager != null) {
			commentDTO.setCommentUserType("MANAGER");
		}else if(verified) {
			commentDTO.setCommentUserType("USER");
		}else {
			result.put("success", false);
			result.put("message", "댓글을 작성할 권한이 없습니다.");
			return result;
		}
		
		// 문의 저장
		commentDTO.setQnaId(qnaId);
		qnaService.insertComment(commentDTO);
		
		result.put("success", true);
		return result;
	}

	
}
	
	
