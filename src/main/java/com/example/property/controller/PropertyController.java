package com.example.property.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.property.dto.ManagerDTO;
import com.example.property.dto.PropertyDTO;
import com.example.property.service.PropertyService;

import jakarta.servlet.http.HttpSession;


@Controller
@RequestMapping("/property")
public class PropertyController {
	@Autowired
	private PropertyService propertyService;
	
	//매물 목록 GET /property/list?keyword=검색어&page=1
	@GetMapping("/list")
	public String list(Model model,
			@RequestParam(name="keyword", defaultValue="")String keyword,
			@RequestParam(name="page", defaultValue="1") int page) {

		int size=9; //한 페이지에 표시할 게시글 수 
		int offset = (page -1)*size; //OFFSET 계산 
		
//		게시글 목록 가져오기 
		List<PropertyDTO> propertyList = propertyService.getPropertyList(keyword, offset, size);
		
		model.addAttribute("propertyList",propertyList);
		model.addAttribute("keyword",keyword); //검색어를 화면 유지용으로 전달 
		
		return "property/list";
}
	//매물 상세보기 GET /property/list/{id}
	@GetMapping("/list/{propertyId}")
	public String detail(@PathVariable("propertyId")int propertyId,
			Model model) {
		
		PropertyDTO property = propertyService.getPropertyById(propertyId);
		model.addAttribute("property", property);
		
		return "property/detail";
	}


//	매물 작성 폼 이동 /GET /property/write(로그인 상태 필수)
	@GetMapping("/write")
	public String writeForm(HttpSession session) {
//		로그인 x 경우 
		if(session.getAttribute("loginManager") == null) {
			return "redirect:/property/manager";
		}
		return "property/write";
	}
// 매물 작성 POST /property/write
	@PostMapping("/write")
	public String write(PropertyDTO propertyDTO, HttpSession session) {
		ManagerDTO loginManager = (ManagerDTO)session.getAttribute("loginManager");
		
		if(loginManager == null) {
			return "redirect:/property/manager";
		}
		
		propertyService.insertProperty(propertyDTO);
		
		return "redirect:/property/list/" + propertyDTO.getPropertyId();
	}
	

}
