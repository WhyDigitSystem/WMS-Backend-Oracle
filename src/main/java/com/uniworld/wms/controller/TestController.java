//package com.uniworld.wms.controller;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RestController;
//
//import com.uniworld.wms.service.BirthdayEmailService;
//
//@RestController
//@RequestMapping("/api/test")
//public class TestController {
//    
//	 @Autowired
//	    private BirthdayEmailService birthdayEmailService;
//	    
//	 @GetMapping("/today")
//	    public String sendTodaysBirthdays() {
//	        birthdayEmailService.sendTodaysBirthdayWishes();
//	        return "Birthday wishes sent for today's birthdays! Check logs.";
//	    }
//}