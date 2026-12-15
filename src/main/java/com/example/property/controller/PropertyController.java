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

	// 매물 목록 GET /property/list?keyword=검색어&type=3&category=5&page=1
	@GetMapping("/list")
	public String list(Model model,
	                   @RequestParam(name = "keyword", defaultValue = "") String keyword,
	                   @RequestParam(name = "type", required = false) Integer type,
	                   @RequestParam(name = "category", required = false) Integer category,
	                   @RequestParam(name = "page", defaultValue = "1") int page) {

	    int size = 9;                                   
	    int total = propertyService.getTotal(keyword, type, category);
	    int totalPage = Math.max(1, (int) Math.ceil((double) total / size));   

	    // 이상한 페이지 번호가 오면 범위 안으로
	    if (page < 1) page = 1;
	    if (page > totalPage) page = totalPage;

	    int offset = (page - 1) * size;
	    List<PropertyDTO> propertyList = propertyService.getPropertyList(keyword, type, category, offset, size);

	    // 아래 페이지 번호는 5개씩 묶어서 표시 (1~5, 6~10 …)
	    int blockSize = 5;
	    int startPage = ((page - 1) / blockSize) * blockSize + 1;
	    int endPage = Math.min(startPage + blockSize - 1, totalPage);

	    model.addAttribute("propertyList", propertyList);
	    model.addAttribute("total", total);
	    model.addAttribute("page", page);
	    model.addAttribute("totalPage", totalPage);
	    model.addAttribute("startPage", startPage);
	    model.addAttribute("endPage", endPage);
	    
	    model.addAttribute("keyword", keyword);
	    model.addAttribute("type", type);
	    model.addAttribute("category", category);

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
	
	
//	수정폼 GET /property/update/{propertyId}
	@GetMapping("/update/{propertyId}")
	public String updateForm(@PathVariable("propertyId")int propertyId, Model model, HttpSession session) {
		// 로그인하지 않았으면 로그인 화면으로 (화면 버튼 숨김과 별개로 서버에서 한 번 더 차단)
			if (session.getAttribute("loginManager") == null) {
					return "redirect:/property/manager";
				}
				
			 PropertyDTO property = propertyService.getPropertyById(propertyId);
			 if (property == null) {
				    return "redirect:/property/list";
				    }
		
		model.addAttribute("photoList", propertyService.getPhotoList(propertyId));
		model.addAttribute("property", property);
		
		return "property/update";
	}
	
	// 수정 POST /property/update/{propertyId}
	@PostMapping("/update/{propertyId}")
	public String update(@PathVariable("propertyId") int propertyId,
	                     PropertyDTO propertyDTO,
	                     @RequestParam(name = "deletePhotoIds", required = false) List<Integer> deletePhotoIds,
	                     @RequestParam(name = "propertyPhoto", required = false) List<MultipartFile> files,
	                     HttpSession session,
	                     RedirectAttributes redirectAttributes) {        

			if (session.getAttribute("loginManager") == null) {
				return "redirect:/property/manager";
			}

			propertyDTO.setPropertyId(propertyId);
			try {
				propertyService.updateProperty(propertyDTO, files, deletePhotoIds);
			} catch (IllegalArgumentException e) {
				redirectAttributes.addFlashAttribute("error", e.getMessage());
				return "redirect:/property/update/" + propertyId;
			}
			return "redirect:/property/list/" + propertyId;
	}
	
	
//	삭제 POST /property/delete/{propertyId}
	@PostMapping("/delete/{propertyId}")
	public String delete(@PathVariable("propertyId") int propertyId) {
		propertyService.deleteProperty(propertyId);
		return "redirect:/property/list";
	}
}