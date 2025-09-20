package com.uniworld.wms.controller;

import java.time.LocalDate;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.uniworld.wms.service.LicenseService;

@RestController
@RequestMapping("/api/License")
public class LicenseController extends BaseController{
	
	@Autowired
	   LicenseService licenseService;
	
	public static final Logger LOGGER = LoggerFactory.getLogger(LicenseController.class);

	    public LicenseController(LicenseService licenseService) {
	        this.licenseService = licenseService;
	    }

	    // Generate license key
	    @GetMapping("/generate")
	    public String generateKey(@RequestParam Long companyId,
	                              @RequestParam String expiryDate) throws Exception {
	        LocalDate expiry = LocalDate.parse(expiryDate);
	        return licenseService.generateLicenseKey(companyId, expiry);
	    }

	    // Validate license key
	    @PostMapping("/validate")
	    public boolean validateKey(@RequestParam Long companyId,@RequestBody String licenseKey) {
	        return licenseService.validateLicenseKey(companyId,licenseKey);
	    }
	}


