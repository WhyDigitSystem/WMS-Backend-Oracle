package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.uniworld.wms.entity.DeKittingChildVO;
import com.uniworld.wms.entity.DeKittingVO;

public interface DeKittingChildRepo extends JpaRepository<DeKittingChildVO, Long>{

	List<DeKittingChildVO> findByDeKittingVO(DeKittingVO deKittingVO);

}
