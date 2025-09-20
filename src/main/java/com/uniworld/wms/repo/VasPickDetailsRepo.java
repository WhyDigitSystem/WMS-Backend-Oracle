package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.VasPickDetailsVO;
import com.uniworld.wms.entity.VasPickVO;
@Repository
public interface VasPickDetailsRepo extends JpaRepository<VasPickDetailsVO, Long>{

	List<VasPickDetailsVO> findByVasPickVO(VasPickVO vasPickVO);

	
}
