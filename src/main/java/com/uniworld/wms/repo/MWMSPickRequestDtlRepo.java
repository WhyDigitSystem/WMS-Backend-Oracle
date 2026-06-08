package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.MWMSPickRequesthdrVO;
import com.uniworld.wms.entity.MWMSPickrequestdtlVO;
import com.uniworld.wms.entity.WMSPickRequestVO;
import com.uniworld.wms.entity.WMSPickrequestdtlVO;

@Repository
public interface MWMSPickRequestDtlRepo extends JpaRepository<MWMSPickrequestdtlVO, Long> {


	List<MWMSPickrequestdtlVO> findByWmsPickRequestVO(MWMSPickRequesthdrVO wmsPickRequestVO);



	
}