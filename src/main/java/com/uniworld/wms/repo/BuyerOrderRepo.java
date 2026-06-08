package com.uniworld.wms.repo;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.uniworld.wms.entity.BuyerOrderVO;

@Repository
public interface BuyerOrderRepo extends JpaRepository<BuyerOrderVO, Long> {

	boolean existsByOrderNoAndOrgIdAndClientAndCustomer(String orderNo, Long orgId, String client, String customer);

	@Query(value = "select * from buyerorder where buyerorderid=?1", nativeQuery = true)
	Optional<BuyerOrderVO> findAllBuyerOrderById(Long id);

	@Query(nativeQuery = true, value = "select concat(prefixfield,lpad(lastno,6,0)) AS docid from m_documenttypemappingdetails where orgid=?1 and finyear=?2 and branchcode=?3 and client=?4 and screencode=?5")
	String getbuyerOrderDocId(Long orgId, String finYear, String branchCode, String client, String screenCode);


//	@Query(nativeQuery = true, value = "select sum(sqty) from stockdetails where orgid=?1 and partno=?6 and branchcode=?3 and\n"
//			+ "partdesc=?7 and batch?8 and warehouse=?4 \n" + "and branch=?5 and client=?2  and status='R'\n"
//			+ " group by partno,partdesc,batch,warehouse")
//	Set<Object[]> getAvilableQty(Long orgId, String client, String branchCode, String warehouse, String branch,
//			String partNo, String partDesc, String batch);

	@Query(nativeQuery = true, value = "select buyer,buyershortname,shipto,billto from buyerorder where orgid=?1 and branch=?2 and branchcode=?3 and client=?4 and docid=?5")
	Set<Object[]> findBuyerShipToBillToFromBuyerOrderForDeliveryChallan(Long orgId, String branch, String branchCode,
			String client, String buyerOrderNo);
	
	
	@Query(nativeQuery =true,value = "SELECT a.partno,\r\n"
			+ "                   a.partdesc,\r\n"
			+ "                   a.batch,\r\n"
			+ "                   a.expdate,\r\n"
			+ "                   b.qty,\r\n"
			+ "                   SUM(sqty) AS total_sqty,\r\n"
			+ "                   b.sku,ROW_NUMBER() OVER (order by a.partno,a.partdesc) AS id\r\n"
			+ "            FROM stockdetails a, boexcelupload b\r\n"
			+ "            WHERE a.orgid = ?1\r\n"
			+ "            and a.client = b.client and a.branch = b.branch\r\n"
			+ "            and b.orderno = ?5 and a.partno = b.partno and a.partdesc = b.partdesc and (a.batch = b.batchno or a.batch is null)\r\n"
			+ "              AND a.branchcode = ?2\r\n"
			+ "              AND a.client = ?3\r\n"
			+ "              AND a.status = 'R'\r\n"
			+ "              AND a.warehouse = ?4\r\n"
			+ "            GROUP BY a.partno, a.partdesc, b.sku, batch, expdate,b.qty\r\n"
			+ "            HAVING SUM(sqty) > 0")
	Set<Object[]> getBoSku(Long orgId, String branchCode, String client,String warehouse,String orderno);

	
//	@Query(nativeQuery =true,value = "select nvl(sum(sqty),0) as sqty from stockdetails where orgid=?1 and partno=?6 and branchcode=?3 and\n"
//			+ "(batch=?7 or batch is null) and warehouse=?4 \n"
//			+ "and branch=?5 and client=?2  and status='R'\n"
//			+ " group by partno,partdesc,batch,warehouse")
//	int getAvilableQty(Long orgId, String client, String branchCode, String warehouse, String branch,
//			String partNo, String batch);

	@Query(nativeQuery = true, value = "select nvl(sum(sqty),0) from stockdetails where orgid=?1 and partno=?6 and branchcode=?3 and (batch=?7 or batch is null) and warehouse=?4 and branch=?5 and client=?2 and status='R'")
	int getAvilableQty(Long orgId, String client, String branchCode, String warehouse, String branch,
	        String partNo, String batch);

	@Query(value = "select * from buyerorder where orgid=?1 and finYear=?2 and branch=?3 and branchcode=?4 and client=?5 and warehouse=?6 Order By docid desc",nativeQuery =true)
	List<BuyerOrderVO> findByBo(Long orgId, String finYear, String branch, String branchCode,
			String client, String warehouse);

	@Query(nativeQuery = true, value = "select c.* from buyerorder c where c.cancel=0 and c.docid not in(\r\n"
			+ "            select a.buyerorderno from\r\n"
			+ "            (\r\n"
			+ "            select orgid,branch,branchcode,client,warehouse,buyerorderno from pickrequest where orgid=?1 and finyear=?2 and branchcode=?3 and warehouse=?4 and client=?5\r\n"
			+ "            group by orgid,branch,branchcode,client,warehouse,buyerorderno \r\n"
			+ "            )a) order by c.docid asc")
	List<BuyerOrderVO> findBuyerRefNoFromBuyerOrderForPickRequest(Long orgId, String finYear, String branchCode,
			String warehouse, String client);

//	@Query(nativeQuery = true, value = "select sum(sqty) from stockdetails where orgid=?1 and partno=?6 and branchcode=?3 and\n"
//			+ "batch=?7 and warehouse=?4 and branch=?5 and client=?2  and status='R'")
//	int getAvlQtyByBO(Long orgId, String client, String branchCode, String warehouse, String branch, String partNo, String batch);
	
	@Query(nativeQuery = true, value = "select nvl(sum(sqty),0) from stockdetails where orgid=?1 and partno=?6 and branchcode=?3 and\n"
			+ "batch=?7 and warehouse=?4 and branch=?5 and client=?2  and status='R'")
	int getAvlQtyByBO(Long orgId, String client, String branchCode, String warehouse, String branch, String partNo, String batch);
	

	@Query("select a.totalOrderQty from BuyerOrderVO a where a.docId=?1")
	int getTotalOrderQty(String buyerOrderNo);

	@Query(value = "select a from BuyerOrderVO a where a.docId=?1")
	BuyerOrderVO findByDocId(String buyerOrderNo);

	BuyerOrderVO findByOrderNoAndOrgIdAndClient(String orderNo, Long orgId, String client);

	@Query(nativeQuery = true, value = "select c.docid, c.docdate, c.orderno, c.orderdate, c.refno, c.refdate, c.invoiceno, c.billto, c.billtoshortname, c.buyer, c.buyershortname, rownum sno " +
	        "from buyerorder c " +
	        "where c.cancel = 0 " +
	        "and c.docid not in ( " +
	        "    select a.buyerorderno " +
	        "    from ( " +
	        "        select orgid, branch, branchcode, customer, client, warehouse, buyerorderno, buyerorderdate " +
	        "        from pickrequest " +
	        "        where orgid = ?1 and finyear = ?2 and branchcode = ?3 and warehouse = ?4 and client = ?5 " +
	        "        group by orgid, branch, branchcode, customer, client, warehouse, buyerorderno, buyerorderdate " +
	        "    ) a " +
	        ") " +
	        "and c.orgid = ?1 and c.finyear = ?2 and c.branchcode = ?3 and c.warehouse = ?4 and c.client = ?5 " +
	        "group by c.docid, c.docdate, c.orderno, c.orderdate, c.refno, c.refdate, c.invoiceno, c.billto, c.billtoshortname, c.buyer, c.buyershortname, rownum " +
	        "order by c.docid asc")
	Set<Object[]> getPendingBuyerOrderDetails(Long orgId, String finYear, String branchCode, String warehouse, String client);
	
	
	

	
	
	
}
