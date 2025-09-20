package com.uniworld.wms.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.TokenVO;

@Repository
public interface TokenRepo extends JpaRepository<TokenVO, String>{

	
}
