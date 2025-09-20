package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.LocationMovementDetailsVO;
import com.uniworld.wms.entity.LocationMovementVO;

public interface LocationMovementDetailsRepo extends JpaRepository<LocationMovementDetailsVO, Long> {

	List<LocationMovementDetailsVO> findByLocationMovementVO(LocationMovementVO locationMovementVO);

}
