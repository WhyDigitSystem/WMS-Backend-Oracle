package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.DeKittingParentVO;
import com.uniworld.wms.entity.DeKittingVO;

public interface DeKittingParentRepo extends JpaRepository<DeKittingParentVO, Long>{

	List<DeKittingParentVO> findByDeKittingVO(DeKittingVO deKittingVO);

}
