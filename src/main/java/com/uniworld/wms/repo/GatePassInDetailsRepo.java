package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.GatePassInDetailsVO;
import com.uniworld.wms.entity.GatePassInVO;

@Repository
public interface GatePassInDetailsRepo extends JpaRepository<GatePassInDetailsVO, Long> {

	List<GatePassInDetailsVO> findByGatePassInVO(GatePassInVO gatePassInVO);

}
