package com.uniworld.wms.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.CodeConversionDetailsVO;
import com.uniworld.wms.entity.CodeConversionVO;

@Repository
public interface CodeConversionDetailsRepo extends JpaRepository<CodeConversionDetailsVO, Long>{

	List<CodeConversionDetailsVO> findByCodeConversionVO(CodeConversionVO codeConversionVO);

}
