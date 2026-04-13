package com.wfd.dot1.cwfm.dao;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Repository;

import com.wfd.dot1.cwfm.dto.ExpiryDTO;
import com.wfd.dot1.cwfm.dto.PlantWorkmenDTO;
import com.wfd.dot1.cwfm.dto.WorkOrderDTO;
import com.wfd.dot1.cwfm.enums.WorkFlowType;
import com.wfd.dot1.cwfm.pojo.PersonOrgLevel;
import com.wfd.dot1.cwfm.pojo.Zone;
import com.wfd.dot1.cwfm.util.QueryFileWatcher;
@Repository
public class DashboardDaoImpl implements DashboardDao{

	 @Autowired
	 private JdbcTemplate jdbcTemplate;
	
	 public String getDashboardCreationQueryForContractor() {
		    return QueryFileWatcher.getQuery("GET_ALL_GATE_PASS_COUNT_FOR_CREATOR");
		}
	 public String getDashboardGatePassActionQueryForContractor() {
		    return QueryFileWatcher.getQuery("GET_ALL_GATE_PASS_ACTION_COUNT_FOR_CREATOR");
		}
	 
	@Override
	public int getGatePassListingDetails(String unitId, String deptId, String gatePassTypeId, String type
			) {
		String query =getDashboardCreationQueryForContractor();
		int count=0;
		SqlRowSet rs = jdbcTemplate.queryForRowSet(query,gatePassTypeId,deptId,deptId,unitId,type,gatePassTypeId,type,deptId,deptId,unitId);
		while (rs.next()) {
			count = rs.getInt("count");
		}
		return count;
	}

	@Override
	public int getGatePassActionListingDetails(String unitId, String deptId, String gatePassTypeId
			) {
		String query =getDashboardGatePassActionQueryForContractor();
		int count=0;
		SqlRowSet rs = jdbcTemplate.queryForRowSet(query,deptId,deptId,unitId,gatePassTypeId);
		while (rs.next()) {
			count = rs.getInt("count");
		}
		return count;
	}
	public String getWorkflowTypeNew() {
	    return QueryFileWatcher.getQuery("GET_WORKFLOW_TYPE_BY_PE_ACTIONID");
	}
	@Override
	public int getWorkFlowTYpeNew(String principalEmployer,String gatePassAction) {
		int workflowTypeId = 0;
		String query = getWorkflowTypeNew();
		SqlRowSet rs = jdbcTemplate.queryForRowSet(query,principalEmployer,gatePassAction);
		if(rs.next()) {
			workflowTypeId = rs.getInt("WorkflowType");
		}
		return workflowTypeId;
	}
	public String getAllGatePassForSquential() {
	    return QueryFileWatcher.getQuery("GET_ALL_GATEPASS_COUNT_FOR_SEQ_APPROVER");
	}
	
	public String getAllGatePassForParallel() {
	    return QueryFileWatcher.getQuery("GET_ALL_GATE_PASS_COUNT_FOR_PARALLEL_APPROVER");
	}
	public String getWorkFlowTypeId() {
		return QueryFileWatcher.getQuery("GET_WORKFLOWTYPEID");
	}
	@Override
public int getWorkFlowTypeId(String unitId, String actionId) {
		String query = getWorkFlowTypeId();
	//String query = "select distinct cwt.WorkflowTypeId from CMSWORKFLOWTYPE cwt  "
	//		+ "join CMSAPPROVERHIERARCHY cah on cah.WorkFlowTypeId=cwt.WorkFlowTypeId where cwt.UnitId=? and cah.Action_id=?";
	SqlRowSet rs =null;
	rs = jdbcTemplate.queryForRowSet(query,unitId,actionId);
	while(rs.next()) {
		return rs.getInt("WorkflowTypeId");
	}
	return 0;
}
	@Override//
	public int getGatePassListingForApprovers(String roleId,int workFlowType,String gatePassTypeId,String deptId,String unitId,String type) {
		SqlRowSet rs =null;
		String query=null;
		int count=0;
		int workflowTypeId = this.getWorkFlowTypeId(unitId, gatePassTypeId);
		if(workFlowType == WorkFlowType.SEQUENTIAL.getWorkFlowTypeId()) {
			query=this.getAllGatePassForSquential();
			
			 rs = jdbcTemplate.queryForRowSet(query,workflowTypeId,workflowTypeId,deptId,deptId,unitId,roleId,gatePassTypeId,type);
		}else {
			query=this.getAllGatePassForParallel();
			 rs = jdbcTemplate.queryForRowSet(query,workflowTypeId,roleId,gatePassTypeId,roleId,gatePassTypeId,deptId,deptId,unitId,type);
		}
		
		while(rs.next()) {
			count = rs.getInt("count");
		}
		return count;
	}

	public String getAllGatePassActionForSquential() {
	    return QueryFileWatcher.getQuery("GET_ALL_GATE_PASS_ACTION_COUNT_FOR_SEQUENTIAL_APPROVER");
	}
	
	public String getAllGatePassActionForParallel() {
	    return QueryFileWatcher.getQuery("GET_ALL_GATE_PASS_ACTION_COUNT_FOR_PARALLEL_APPROVER");
	}
	@Override
	public int getGatePassActionListingForApprovers(String roleId,int workFlowType,String gatePassTypeId,String deptId,String unitId) {
		SqlRowSet rs =null;
		String query=null;
		int count=0;
		int workflowTypeId = this.getWorkFlowTypeId(unitId, gatePassTypeId);
		if(workFlowType == WorkFlowType.SEQUENTIAL.getWorkFlowTypeId()) {
			query=this.getAllGatePassActionForSquential();
			
			 rs = jdbcTemplate.queryForRowSet(query,gatePassTypeId,workflowTypeId,workflowTypeId,gatePassTypeId,gatePassTypeId,gatePassTypeId,roleId,deptId,deptId,unitId);
		}else {
			query=this.getAllGatePassActionForParallel();
			 rs = jdbcTemplate.queryForRowSet(query,gatePassTypeId,workflowTypeId,roleId,gatePassTypeId,roleId,gatePassTypeId,deptId,deptId,unitId);
		}
		
		while(rs.next()) {
			count = rs.getInt("count");
		}return count;
	}
	@Override
	public int getActiveWorkmen(String userId) {
		String sql = "select COUNT(*) from GATEPASSMAIN where GatePassTypeId in ('1','2','12','15') and GatePassStatus=4 and UpdatedBy=?";

   return jdbcTemplate.queryForObject(sql, Integer.class, userId);
    }
	@Autowired
	private NamedParameterJdbcTemplate namedJdbcTemplate;

	@Override
	public List<PlantWorkmenDTO> getPlantWorkmen(List<PersonOrgLevel> peList) {

	    if (peList == null || peList.isEmpty()) {
	        return new ArrayList<>();
	    }

	    List<String> peIds = peList.stream()
	            .map(PersonOrgLevel::getId)
	            .collect(Collectors.toList());

	    String sql =
	            "SELECT cpe.NAME AS UnitId, COUNT(*) AS cnt " +
	            "FROM GATEPASSMAIN gpm " +
	            "JOIN CMSPRINCIPALEMPLOYER cpe ON cpe.UNITID = gpm.UnitId " +
	            "WHERE gpm.GatePassTypeId IN ('1','2','12','15') " +
	            "AND gpm.GatePassStatus = 4 " +
	            "AND gpm.UnitId IN (:ids) " +
	            "GROUP BY cpe.NAME";

	    MapSqlParameterSource params = new MapSqlParameterSource();
	    params.addValue("ids", peIds);

	    return namedJdbcTemplate.query(sql, params, (rs, i) -> {
	        PlantWorkmenDTO dto = new PlantWorkmenDTO();
	        dto.setPlantName(rs.getString("UnitId"));
	        dto.setActiveCount(rs.getInt("cnt"));
	        return dto;
	    });
	}
	
	@Override
    public List<WorkOrderDTO> getActiveWO(List<PersonOrgLevel> contList) {
		/*
		 * return jdbcTemplate.query(
		 * "SELECT 1001 WORKORDERID, 'WO-001' wo, 'ABC' contractor, 10 cnt", (rs, i) ->
		 * { WorkOrderDTO dto = new WorkOrderDTO();
		 * dto.setWoId(rs.getLong("WORKORDERID")); dto.setWoNumber(rs.getString("wo"));
		 * dto.setContractorName(rs.getString("contractor"));
		 * dto.setWorkmenCount(rs.getInt("cnt")); return dto; } );
		 */
		   if (contList == null || contList.isEmpty()) {
		        return new ArrayList<>();
		    }

		    List<String> contIds = contList.stream()
		            .map(PersonOrgLevel::getId)
		            .collect(Collectors.toList());
		    String query = "  SELECT wo.WORKORDERID,  "
		    		+ "    WO.SAP_WORKORDER_NUM,  "
		    		+ "    CC.NAME AS CONTRACTOR_NAME,cc.CONTRACTORID,  "
		    		+ "    COUNT(DISTINCT GPM.AadharNumber) AS WMCOUNT  "
		    		+ "  "
		    		+ "FROM GATEPASSMAIN GPM   "
		    		+ "  "
		    		+ "JOIN CMSWORKORDER WO   "
		    		+ "    ON WO.WORKORDERID = GPM.WorkorderId  "
		    		+ "  "
		    		+ "JOIN CMSCONTRACTOR CC   "
		    		+ "    ON CC.CONTRACTORID = GPM.ContractorId  "
		    		+ "  "
		    		+ "WHERE GPM.GatePassStatus = 4  "
		    		+ "AND GPM.GatePassTypeId IN ('1','2','12','15')  "
		    		+ "  "
		    		+ "AND WO.CONTRACTORID IN (:ids)  "
		    		+ "AND WO.VALIDDT > GETDATE()  "
		    		+ "  "
		    		+ "GROUP BY   "
		    		+ "    WO.SAP_WORKORDER_NUM,wo.WORKORDERID,  "
		    		+ "    CC.NAME,cc.CONTRACTORID  "
		    		+ "  "
		    		+ "ORDER BY WMCOUNT DESC;";
		    
		    MapSqlParameterSource params = new MapSqlParameterSource();
		    params.addValue("ids", contIds);

		    return namedJdbcTemplate.query(query, params, (rs, i) -> {
		    	WorkOrderDTO dto = new WorkOrderDTO();
		        dto.setWoNumber(rs.getString("SAP_WORKORDER_NUM"));
		        dto.setContractorName(rs.getString("CONTRACTOR_NAME"));
		        dto.setWorkmenCount(rs.getInt("WMCOUNT"));
		        dto.setWoId(Long.parseLong(rs.getString("WORKORDERID")));
		        dto.setContractorId(rs.getString("CONTRACTORID"));
		        return dto;
		    });
    }
	
	@Override
	public int getActiveWorkOrderCount(List<PersonOrgLevel> contList) {

	    if (contList == null || contList.isEmpty()) {
	        return 0;
	    }

	    // 🔹 Extract contractor IDs
	    List<String> contractorIds = contList.stream()
	            .map(PersonOrgLevel::getId)
	            .collect(Collectors.toList());

	    // 🔹 Create placeholders (?, ?, ?)
	    String placeholders = contractorIds.stream()
	            .map(id -> "?")
	            .collect(Collectors.joining(","));

	    String sql = "SELECT COUNT(DISTINCT cwo.WORKORDERID) " +
	                 "FROM CMSWORKORDER cwo " +
	                 "JOIN CMSSUBCONTRACTOR sub ON cwo.SAP_WORKORDER_NUM = sub.WORKORDER_NO " +
	                 "JOIN CMSCONTRACTOR c ON sub.SUB_CONTRACTOR_ID = c.CODE " +
	                 "WHERE c.CONTRACTORID IN (" + placeholders + ") " +
	                 "AND GETDATE() BETWEEN cwo.VALIDFROM AND cwo.VALIDDT";

	    // 🔹 Execute query
	    Integer count = jdbcTemplate.queryForObject(
	            sql,
	            contractorIds.toArray(),
	            Integer.class
	    );

	    return count != null ? count : 0;
	}
	
	@Override
	public int getActiveLicenseCount(List<PersonOrgLevel> contList, String licenseType) {

	    if (contList == null || contList.isEmpty()) {
	        return 0;
	    }

	    // 🔹 Extract contractor IDs
	    List<String> contractorIds = contList.stream()
	            .map(PersonOrgLevel::getId)
	            .collect(Collectors.toList());

	    // 🔹 Create placeholders (?, ?, ?)
	    String placeholders = contractorIds.stream()
	            .map(id -> "?")
	            .collect(Collectors.joining(","));

	    String sql = "SELECT COUNT(DISTINCT wc.WC_CODE) " +
	                 "FROM CMSCONTRACTOR_WC wc " +
	                 "WHERE wc.CONTRACTORID IN (" + placeholders + ") " +
	                 "AND GETDATE() BETWEEN wc.WC_FROM_DTM AND wc.WC_TO_DTM " +
	                 "AND wc.LICENCE_TYPE = ?";

	    // 🔹 Prepare parameters (IDs + licenseType)
	    List<Object> params = new ArrayList<>(contractorIds);
	    params.add(licenseType);

	    Integer count = jdbcTemplate.queryForObject(
	            sql,
	            params.toArray(),
	            Integer.class
	    );

	    return count != null ? count : 0;
	}
	
	@Override
	public List<PlantWorkmenDTO> getPlanContractortWorkmen(List<PersonOrgLevel> peList) {

	    if (peList == null || peList.isEmpty()) {
	        return new ArrayList<>();
	    }

	    List<String> peIds = peList.stream()
	            .map(PersonOrgLevel::getId)
	            .collect(Collectors.toList());

	  
	    
String query = "SELECT  "
		+ "    cpe.NAME AS UnitId, "
		+ " "
		+ "    ( "
		+ "        SELECT COUNT(DISTINCT cc.ContractorId) "
		+ "        FROM CMSCONTRPEMM cc "
		+ "        WHERE cc.UNITID = cpe.UNITID "
		+ "    ) AS contractorCount, "
		+ " "
		+ "    ( "
		+ "        SELECT COUNT(DISTINCT gpm.AadharNumber) "
		+ "        FROM GATEPASSMAIN gpm "
		+ "        WHERE gpm.UnitId = cpe.UnitId "
		+ "        AND gpm.GatePassTypeId IN ('1','2','12','15') "
		+ "        AND gpm.GatePassStatus = 4 "
		+ "    ) AS wmCount "
		+ " "
		+ "FROM CMSPRINCIPALEMPLOYER cpe "
		+ "WHERE cpe.UNITID IN (:ids)";

	    MapSqlParameterSource params = new MapSqlParameterSource();
	    params.addValue("ids", peIds);

	    return namedJdbcTemplate.query(query, params, (rs, i) -> {
	        PlantWorkmenDTO dto = new PlantWorkmenDTO();
	        dto.setPlantName(rs.getString("UnitId"));
	        dto.setActiveCount(rs.getInt("wmCount"));
	        dto.setContractorCount(rs.getInt("contractorCount"));
	        return dto;
	    });
	}
	
	@Override
	public  List<ExpiryDTO> getExpiryList(List<PersonOrgLevel> contList) {

	    if (contList == null || contList.isEmpty()) {
	        return new ArrayList<>();
	    }

	    List<String> contIds = contList.stream()
	            .map(PersonOrgLevel::getId)
	            .collect(Collectors.toList());

	  
	    
String query = "SELECT  "
		+ "    CODE, "
		+ "    TYPE, "
		+ "    MIN(EXPIRY_DATE) AS EXPIRY_DATE,    "
		+ "    CONTRACTOR_NAME, "
		+ "    DATEDIFF(DAY, GETDATE(), MIN(EXPIRY_DATE)) AS DAYS_LEFT "
		+ " FROM ( "
		+ " "
		+ "    SELECT  "
		+ "        llwc.LICENSE_NUMBER AS CODE, "
		+ "        llwc.LICENSE_TYPE AS TYPE, "
		+ "        wc.WC_TO_DTM AS EXPIRY_DATE, "
		+ "        cc.NAME AS CONTRACTOR_NAME "
		+ "    FROM CMSWORKORDER_LLWC llwc  "
		+ "    JOIN CMSCONTRACTOR_WC wc  "
		+ "        ON llwc.LICENSE_NUMBER = wc.WC_CODE  "
		+ "    JOIN CMSCONTRACTOR cc  "
		+ "        ON cc.CONTRACTORID = wc.CONTRACTORID "
		+ "    WHERE wc.CONTRACTORID IN (:ids) "
		+ "    AND wc.WC_TO_DTM BETWEEN GETDATE() AND DATEADD(DAY, 30, GETDATE()) "
		+ " "
		+ "    UNION ALL "
		+ " "
		+ "    SELECT  "
		+ "        cwo.SAP_WORKORDER_NUM AS CODE, "
		+ "        'WO' AS TYPE, "
		+ "        cwo.VALIDDT AS EXPIRY_DATE, "
		+ "        cc.NAME AS CONTRACTOR_NAME "
		+ "    FROM CMSWORKORDER cwo  "
		+ "    JOIN CMSCONTRACTOR cc  "
		+ "        ON cwo.CONTRACTORID = cc.CONTRACTORID "
		+ "    WHERE cwo.CONTRACTORID IN (:ids) "
		+ "    AND cwo.VALIDDT BETWEEN GETDATE() AND DATEADD(DAY, 30, GETDATE()) "
		+ " "
		+ ") t "
		+ " "
		+ " GROUP BY  "
		+ "    CODE, "
		+ "    TYPE, "
		+ "    CONTRACTOR_NAME "
		+ " "
		+ " ORDER BY EXPIRY_DATE;";

	    MapSqlParameterSource params = new MapSqlParameterSource();
	    params.addValue("ids", contIds);

	    return namedJdbcTemplate.query(query, params, (rs, i) -> {
	    	ExpiryDTO dto = new ExpiryDTO();
	        dto.setContractorName(rs.getString("CONTRACTOR_NAME"));
	        dto.setExpiryDate(rs.getString("EXPIRY_DATE"));
	        dto.setType(rs.getString("TYPE"));
	        dto.setDaysLeft(rs.getInt("DAYS_LEFT"));
	        dto.setLicenseNo(rs.getString("CODE"));
	        return dto;
	    });
	}
	@Override
	public List<WorkOrderDTO> getWorkmenByWO(long woId,String contractorId) {
		// TODO Auto-generated method stub
		List<WorkOrderDTO> list = new ArrayList<WorkOrderDTO>();
		String query = "select gpm.gatepassid,gpm.AadharNumber,CONCAT(COALESCE(gpm.FirstName, ''), ' ', COALESCE(gpm.LastName, '')) AS FullName"
				+ " from gatepassmain gpm where WorkorderId = ? and ContractorId = ? and GPM.GatePassStatus = 4 "
				+ " AND GPM.GatePassTypeId IN ('1','2','12','15')";
		SqlRowSet rs = jdbcTemplate.queryForRowSet(query,woId,contractorId);
		while(rs.next()) {
			WorkOrderDTO dto = new WorkOrderDTO();
			dto.setAadharNumber(rs.getString("AadharNumber"));
			dto.setGatepassId(rs.getString("gatepassid"));
			dto.setFullname(rs.getString("FullName"));
			list.add(dto);
		}
		return list;
	}
}
