package com.uniworld.wms.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import org.apache.commons.lang3.StringUtils;
import com.uniworld.wms.common.CommonConstant;
import com.uniworld.wms.common.UserConstants;
import com.uniworld.wms.dto.ResponseDTO;
import com.uniworld.wms.entity.MWMSPickRequesthdrVO;

import com.uniworld.wms.service.MWMSPickRequestService;


@CrossOrigin
@RestController
@RequestMapping("/api/mwmspickrequest")
public class MWMSPickRequestController {

	public static final Logger LOGGER = LoggerFactory.getLogger(WMSPickRequestController.class);
	
	@Autowired
	MWMSPickRequestService wmsPickRequestService;

	@GetMapping("/findAllPick")
	public ResponseEntity<?> findAllPickRequest(@RequestParam String finYear, @RequestParam String branchCode,
			@RequestParam String client) {
		try {
			List<MWMSPickRequesthdrVO> pickRequests = new ArrayList<>();
			pickRequests = wmsPickRequestService.findAllPickRequest(finYear, branchCode, client);
			return ResponseEntity.ok(pickRequests);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching pick requests");
		}
	}
	
//	@GetMapping("/findAllPick")
//	public ResponseEntity<ResponseDTO> findAllPickRequest(@RequestParam String finYear, @RequestParam String branchCode,
//			@RequestParam String client) {
//		String methodName = "findAllPickRequest()";
//		LOGGER.debug(CommonConstant.STARTING_METHOD, methodName);
//		String errorMsg = null;
//		Map<String, Object> responseObjectsMap = new HashMap<>();
//		ResponseDTO responseDTO = null;
//		List<WMSPickRequestVO> pickRequests = new ArrayList<>();
//		try {
//			pickRequests = wmsPickRequestService.findAllPickRequest(finYear, branchCode, client);
//		} catch (Exception e) {
//			errorMsg = e.getMessage();
//			LOGGER.error(UserConstants.ERROR_MSG_METHOD_NAME, methodName, errorMsg);
//		}
//		if (StringUtils.isBlank(errorMsg)) {
//			responseObjectsMap.put(CommonConstant.STRING_MESSAGE,
//					"pickRequests information get successfully By OrgId");
//			responseObjectsMap.put("pickRequests", pickRequests);
//			responseDTO = createServiceResponse(responseObjectsMap);
//		} else {
//			responseDTO = createServiceResponseError(responseObjectsMap,
//					"pickRequests information receive failed By OrgId", errorMsg);
//		}
//		LOGGER.debug(CommonConstant.ENDING_METHOD, methodName);
//		return ResponseEntity.ok().body(responseDTO);
//
//	}
	
	
//	@GetMapping("/{id}")
//	public ResponseEntity<ResponseDTO> getPickRequestById(@PathVariable Long id) {
//		String methodName = "getPickRequestById()";
//		LOGGER.debug(CommonConstant.STARTING_METHOD, methodName);
//		String errorMsg = null;
//		Map<String, Object> responseObjectsMap = new HashMap<>();
//		ResponseDTO responseDTO = null;
//		WMSPickRequestVO pickRequests=null;
//		try {
//			pickRequests = wmsPickRequestService.getPickRequestById(id);
//		} catch (Exception e) {
//			errorMsg = e.getMessage();
//			LOGGER.error(UserConstants.ERROR_MSG_METHOD_NAME, methodName, errorMsg);
//		}
//		if (StringUtils.isBlank(errorMsg)) {
//			responseObjectsMap.put(CommonConstant.STRING_MESSAGE,
//					"pickRequests information get successfully By OrgId");
//			responseObjectsMap.put("pickRequests", pickRequests);
//			responseDTO = createServiceResponse(responseObjectsMap);
//		} else {
//			responseDTO = createServiceResponseError(responseObjectsMap,
//					"pickRequests information receive failed By OrgId", errorMsg);
//		}
//		LOGGER.debug(CommonConstant.ENDING_METHOD, methodName);
//		return ResponseEntity.ok().body(responseDTO);
//
//	}
	
	

	@GetMapping("/{id}")
	public ResponseEntity<?> getPickRequestById(@PathVariable Long id) {
		try {
			MWMSPickRequesthdrVO pickRequest = wmsPickRequestService.getPickRequestById(id);
			return ResponseEntity.ok(pickRequest);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching pick request");
		}
	}

	@PutMapping("/updatePick")
	public ResponseEntity<ResponseDTO> createUpdatePickRequest(@RequestParam Long pickRequestHdrId,@RequestParam List<Long> pickRequestDtlId ) {
		String methodName = "createUpdatePickRequest()";
		LOGGER.debug(CommonConstant.STARTING_METHOD, methodName);
		String errorMsg = null;
		Map<String, Object> responseObjectsMap = new HashMap<>();
		ResponseDTO responseDTO = null;
		try {
			Map<String, Object> mwmsPickRequesthdrVO = wmsPickRequestService.createUpdatePickRequestNew(pickRequestHdrId,pickRequestDtlId);
			responseObjectsMap.put(CommonConstant.STRING_MESSAGE, "Success Fully Updated");
			responseObjectsMap.put("mwmsPickRequesthdrVO", mwmsPickRequesthdrVO.get("wmsPickRequestVO"));
			responseDTO = createServiceResponse(responseObjectsMap);
		} catch (Exception e) {
			errorMsg = e.getMessage();
			LOGGER.error(UserConstants.ERROR_MSG_METHOD_NAME, methodName, errorMsg);
			responseDTO = createServiceResponseError(responseObjectsMap, errorMsg, errorMsg);
		}
		LOGGER.debug(CommonConstant.ENDING_METHOD, methodName);
		return ResponseEntity.ok().body(responseDTO);
	}
	

	private ResponseDTO createServiceResponseError(Map<String, Object> responseObjectsMap, String errorMsg,
			String errorMsg2) {
		// TODO Auto-generated method stub
		return null;
	}

	private ResponseDTO createServiceResponse(Map<String, Object> responseObjectsMap) {
		// TODO Auto-generated method stub
		return null;
	}

//    @PostMapping
//    public ResponseEntity<?> createPickRequest(@RequestBody WMSPickrequestDTO pickRequestDTO) {
//        try {
//            Map<String, Object> response = wmsPickRequestService.createUpdatePickRequest(pickRequestDTO);
//            return ResponseEntity.status(HttpStatus.CREATED).body(response);
//        } catch (ApplicationException e) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error creating pick request");
//        }
//    }
//
//    @PutMapping("/{id}")
//    public ResponseEntity<?> updatePickRequest(@PathVariable Long id, @RequestBody WMSPickrequestDTO pickRequestDTO) {
//        try {
//            pickRequestDTO.setId(id);
//            Map<String, Object> response = wmsPickRequestService.createUpdatePickRequest(pickRequestDTO);
//            return ResponseEntity.ok(response);
//        } catch (ApplicationException e) {
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
//        } catch (Exception e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating pick request");
//        }
//    }

}