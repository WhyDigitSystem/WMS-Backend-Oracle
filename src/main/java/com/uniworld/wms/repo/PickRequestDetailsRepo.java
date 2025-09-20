package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.PickRequestDetailsVO;
import com.uniworld.wms.entity.PickRequestVO;

@Repository
public interface PickRequestDetailsRepo extends JpaRepository<PickRequestDetailsVO, Long>{

	List<PickRequestDetailsVO> findByPickRequestVO(PickRequestVO pickRequestVO);

}
