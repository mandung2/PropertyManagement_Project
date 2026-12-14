package com.example.property.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.property.dto.ManagerDTO;
import com.example.property.service.ManagerService;

import jakarta.servlet.http.HttpSession;


@Controller
public class ManagerController {
	@Autowired
	ManagerService managerService;
	//로그인 폼으로 이동 GET /property/manager
	@GetMapping("/property/manager")
	public String loginForm() {
		return "manager/login";
	}

// 로그인 처리 POST /property/manager
	@PostMapping("/property/manager")
	public String login(@RequestParam("loginId")String loginId,
						@RequestParam("pwd")String pwd,
						HttpSession session,
						RedirectAttributes redirectAttributes) {
		ManagerDTO loginManager = managerService.login(loginId,pwd);
		
		if(loginManager==null) {
			redirectAttributes.addFlashAttribute("error", "아이디 또는 비밀번호가 올바르지 않습니다");
			return "redirect:/property/manager";
			
		}
		session.setAttribute("loginManager", loginManager);
		return "redirect:/property";
	}

	// 로그아웃 GET /property/logout
	@GetMapping("/property/logout")
	public String logout(HttpSession session) {
	    session.invalidate();               // 세션 삭제
	    return "redirect:/property/list";   // 매물 목록으로 (기획서 기준)
	}
}
