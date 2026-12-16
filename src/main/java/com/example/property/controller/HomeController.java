package com.example.property.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.example.property.service.PropertyService;

@Controller
public class HomeController {
	
	 @Autowired
	    private PropertyService propertyService;
	 
	@GetMapping({"/", "/property"})
	public String home(Model model) {
		 model.addAttribute("latestList", propertyService.getLatestList());   // 최신 매물 3개
	        return "index";   
	}
}
