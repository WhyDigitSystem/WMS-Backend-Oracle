package com.uniworld.wms.service;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.uniworld.wms.dto.VasPickDTO;
import com.uniworld.wms.entity.VasPickVO;
import com.uniworld.wms.entity.WMSPickRequestVO;
import com.uniworld.wms.exception.ApplicationException;

@Service
public interface VasPickService {

	// VASPICK

	Map<String, Object> createUpdateVasPic(VasPickDTO vasPicDTO) throws ApplicationException;

	Optional<VasPickVO> getVaspickById(Long id);

	List<VasPickVO> getAllVaspick(Long orgId, String branchCode, String client, String branch, String finYear,
			String warehouse);

	String getVasPickDocId(Long orgId, String finYear, String branch, String branchCode, String client);

	List<Map<String, Object>> getVasPicGridDetails(Long orgId, String branchCode, String client, String warehouse,
			String stateStatus, String branch, String bintype);


}
