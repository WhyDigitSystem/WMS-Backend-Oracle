package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.WMSPickRequestVO;
import com.uniworld.wms.entity.WMSPickrequestdtlVO;

@Repository
public interface WMSPickRequestDtlRepo extends JpaRepository<WMSPickrequestdtlVO, Long> {


	List<WMSPickrequestdtlVO> findByWmsPickRequestVO(WMSPickRequestVO wmsPickRequestVO);



	
}