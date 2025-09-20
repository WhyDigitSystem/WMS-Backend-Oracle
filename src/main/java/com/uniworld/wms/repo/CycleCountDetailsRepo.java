package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.CycleCountDetailsVO;
import com.uniworld.wms.entity.CycleCountVO;

public interface CycleCountDetailsRepo extends JpaRepository<CycleCountDetailsVO, Long>{

	List<CycleCountDetailsVO> findByCycleCountVO(CycleCountVO cycleCountVO);

}
