package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.PutAwayDetailsVO;
import com.uniworld.wms.entity.PutAwayVO;

public interface PutAwayDetailsRepo extends JpaRepository<PutAwayDetailsVO, Long> {

	List<PutAwayDetailsVO> findByPutAwayVO(PutAwayVO putAwayVO);

}
