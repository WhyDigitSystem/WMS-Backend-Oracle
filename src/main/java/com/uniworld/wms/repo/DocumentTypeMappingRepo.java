package com.uniworld.wms.repo;

import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.uniworld.wms.entity.DocumentTypeMappingVO;

public interface DocumentTypeMappingRepo extends JpaRepository<DocumentTypeMappingVO, Long> {

	
	@Query(nativeQuery = true, value = "SELECT \r\n"
		    + "    b.screenname, \r\n"
		    + "    b.screencode, \r\n"
		    + "    b.client, \r\n"
		    + "    b.clientcode, \r\n"
		    + "    b.doccode,\r\n"
		    + "    ?4 finyear,\r\n"
		    + "    ?2 AS branch,\r\n"
		    + "    ?3 AS branchcode,\r\n"
		    + "    ?5 AS finyearidentifier,\r\n"
		    + "    (?3|| ?5|| b.clientcode|| b.doccode) AS prefixfield\r\n"
		    + "FROM (\r\n"
		    + "    SELECT clientcode, client, doccode, screencode, screenname \r\n"
		    + "    FROM m_documenttypedetails  \r\n"
		    + "    WHERE orgid = ?1 and client = 'VINFAST AUTO'\r\n"
		    + "      AND NOT EXISTS (\r\n"
		    + "        SELECT 1 \r\n"
		    + "        FROM m_documenttypemappingdetails \r\n"
		    + "        WHERE finyear = ?4 \r\n"
		    + "          AND orgid = ?1\r\n"
		    + "          AND branch = ?2\r\n"
		    + "          AND m_documenttypemappingdetails.client = m_documenttypedetails.client\r\n"
		    + "          AND m_documenttypemappingdetails.clientcode = m_documenttypedetails.clientcode\r\n"
		    + "          AND m_documenttypemappingdetails.screencode = m_documenttypedetails.screencode\r\n"
		    + "          AND m_documenttypemappingdetails.doccode = m_documenttypedetails.doccode\r\n"
		    + "    )\r\n"
		    + ") b")
		Set<Object[]> getPendingDoctypeMapping(Long orgId, String branch, String branchCode, String finYear, String finYearIdentifier);

	List<DocumentTypeMappingVO> findByOrgId(Long orgId);

}
