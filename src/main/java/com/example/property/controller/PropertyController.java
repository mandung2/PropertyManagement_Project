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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.property.dto.PropertyDTO;
import com.example.property.service.PropertyService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/property")
public class PropertyController {

	@Autowired
	private PropertyService propertyService;

	// 매물 목록 GET /property/list?keyword=검색어&page=1
	@GetMapping("/list")
	public String list(Model model,
			@RequestParam(name = "keyword", defaultValue = "") String keyword,
			@RequestParam(name = "page", defaultValue = "1") int page) {

		int size = 9;                     
		int offset = (page - 1) * size;  

		// 매물 목록 가져오기
		List<PropertyDTO> propertyList = propertyService.getPropertyList(keyword, offset, size);

		model.addAttribute("propertyList", propertyList);
		model.addAttribute("keyword", keyword);   

		return "property/list";
	}

	// 매물 상세 GET /property/list/{propertyId}
	@GetMapping("/list/{propertyId}")
	public String detail(@PathVariable("propertyId") int propertyId, Model model) {

		PropertyDTO property = propertyService.getPropertyById(propertyId);

		// 없는 매물 번호로 들어오면 목록으로 돌려보냄 (화면에서 null 오류 방지)
		if (property == null) {
			return "redirect:/property/list";
		}

		model.addAttribute("property", property);
		model.addAttribute("photoList", propertyService.getPhotoList(propertyId));   // 상세 슬라이더용 사진 목록

		return "property/detail";
	}

	// 매물 등록 폼 GET /property/write (관리자만)
	@GetMapping("/write")
	public String writeForm(HttpSession session) {

		// 로그인하지 않았으면 로그인 화면으로
		if (session.getAttribute("loginManager") == null) {
			return "redirect:/property/manager";
		}

		return "property/write";
	}

	// 매물 등록 처리 POST /property/write (관리자만)
	@PostMapping("/write")
	public String write(PropertyDTO propertyDTO,
			@RequestParam(name = "propertyPhoto", required = false) List<MultipartFile> files,
			HttpSession session,
			RedirectAttributes redirectAttributes) {

		// 로그인하지 않았으면 로그인 화면으로 (화면 버튼 숨김과 별개로 서버에서 한 번 더 차단)
		if (session.getAttribute("loginManager") == null) {
			return "redirect:/property/manager";
		}

		try {
			// 매물 1행 + 사진 N행 저장 (Service 의 @Transactional 로 묶여 있음)
			propertyService.insertProperty(propertyDTO, files);
		} catch (IllegalArgumentException e) {
			// 사진 10장 초과, 이미지가 아닌 파일 등 → 등록 화면으로 돌아가 오류 문구 표시
			redirectAttributes.addFlashAttribute("error", e.getMessage());
			return "redirect:/property/write";
		}

		// 등록 후 방금 만든 매물의 상세 화면으로 (selectKey 로 새 번호가 DTO 에 들어 있음)
		return "redirect:/property/list/" + propertyDTO.getPropertyId();
	}
}