package com.wfd.dot1.cwfm.dao;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.CallableStatementCallback;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.rowset.SqlRowSet;
import org.springframework.stereotype.Repository;

import com.wfd.dot1.cwfm.dto.AckExpiryDTO;
import com.wfd.dot1.cwfm.dto.BusinessTypePEDTO;
import com.wfd.dot1.cwfm.dto.ContractorWorkmenDTO;
import com.wfd.dot1.cwfm.dto.DashboardDTO;
import com.wfd.dot1.cwfm.dto.DepartmentWorkmenDTO;
import com.wfd.dot1.cwfm.dto.ExpiryDTO;
import com.wfd.dot1.cwfm.dto.PEContractorDTO;
import com.wfd.dot1.cwfm.dto.PlantWorkmenDTO;
import com.wfd.dot1.cwfm.dto.PvcTypeDTO;
import com.wfd.dot1.cwfm.dto.WorkOrderDTO;
import com.wfd.dot1.cwfm.pojo.PersonOrgLevel;

@Repository
public class DashboardDaoImpl implements DashboardDao {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public DashboardDTO getDashboardData(String userId, String roleName,
                                         List<PersonOrgLevel> peList,
                                         List<PersonOrgLevel> contList) {

        DashboardDTO dashboard = new DashboardDTO();

        String peIds = peList == null ? "" :
                peList.stream()
                        .map(PersonOrgLevel::getId)
                        .filter(id -> id != null && !id.trim().isEmpty())
                        .collect(Collectors.joining(","));

        String contIds = contList == null ? "" :
                contList.stream()
                        .map(PersonOrgLevel::getId)
                        .filter(id -> id != null && !id.trim().isEmpty())
                        .collect(Collectors.joining(","));

        String sql = "{call USP_GET_ROLE_DASHBOARD_DATA(?,?,?,?)}";

        jdbcTemplate.execute((Connection con) -> {
            CallableStatement cs = con.prepareCall(sql);
            cs.setString(1, userId);
            cs.setString(2, roleName);
            cs.setString(3, peIds);
            cs.setString(4, contIds);
            return cs;
        }, (CallableStatementCallback<Void>) cs -> {

            boolean hasResults = cs.execute();
            int resultSetIndex = 0;

            while (hasResults) {
                try (ResultSet rs = cs.getResultSet()) {

                    if (resultSetIndex == 0) {
                        if (rs.next()) {
                            dashboard.setActiveWorkmen(rs.getInt("ActiveWorkmen"));
                            dashboard.setActiveWO(rs.getInt("ActiveWO"));
                            dashboard.setActiveLL(rs.getInt("ActiveLL"));
                            dashboard.setActiveWC(rs.getInt("ActiveWC"));
                            dashboard.setActiveESIC(rs.getInt("ActiveESIC"));
                            dashboard.setPendingRequests(rs.getInt("PendingRequests"));
                        }
                    } else if (resultSetIndex == 1) {
                        List<PlantWorkmenDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            PlantWorkmenDTO dto = new PlantWorkmenDTO();
                            dto.setPlantName(rs.getString("PlantName"));
                            dto.setActiveCount(rs.getInt("CountValue"));
                            list.add(dto);
                        }
                        dashboard.setPlantWorkmenList(list);

                    } else if (resultSetIndex == 2) {
                        List<ContractorWorkmenDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            ContractorWorkmenDTO dto = new ContractorWorkmenDTO();
                            dto.setContractorId(rs.getString("ContractorId"));
                            dto.setContractorName(rs.getString("ContractorName"));
                            dto.setWorkmenCount(rs.getInt("WorkmenCount"));
                            list.add(dto);
                        }
                        dashboard.setContractorWorkmenList(list);

                    } else if (resultSetIndex == 3) {
                        List<WorkOrderDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            WorkOrderDTO dto = new WorkOrderDTO();
                            dto.setWoId(rs.getLong("WORKORDERID"));
                            dto.setWoNumber(rs.getString("SAP_WORKORDER_NUM"));
                            dto.setContractorName(rs.getString("CONTRACTOR_NAME"));
                            dto.setContractorId(rs.getString("CONTRACTORID"));
                            dto.setPlantName(rs.getString("PlantName"));
                            dto.setWorkmenCount(rs.getInt("WMCOUNT"));
                            list.add(dto);
                        }
                        dashboard.setActiveWOList(list);

                    } else if (resultSetIndex == 4) {
                        List<ExpiryDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            ExpiryDTO dto = new ExpiryDTO();
                            dto.setLicenseNo(rs.getString("GatePassId"));
                            dto.setContractorName(rs.getString("ContractorName"));
                            dto.setExpiryDate(rs.getString("ExpiryDate"));
                            dto.setDaysLeft(rs.getInt("DaysLeft"));
                            dto.setType(rs.getString("Type"));
                            list.add(dto);
                        }
                        dashboard.setExpiryList(list);

                    } else if (resultSetIndex == 5) {
                        List<PvcTypeDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            PvcTypeDTO dto = new PvcTypeDTO();
                            dto.setPvcType(rs.getString("PVCType"));
                            dto.setTotalCount(rs.getInt("TotalCount"));
                            list.add(dto);
                        }
                        dashboard.setPvcTypeList(list);

                    } else if (resultSetIndex == 6) {
                        List<AckExpiryDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            AckExpiryDTO dto = new AckExpiryDTO();
                            dto.setGatePassId(rs.getString("GatePassId"));
                            dto.setWorkmanName(rs.getString("WorkmanName"));
                            dto.setContractorName(rs.getString("ContractorName"));
                            dto.setExpiryDate(rs.getString("ExpiryDate"));
                            dto.setDaysLeft(rs.getInt("DaysLeft"));
                            list.add(dto);
                        }
                        dashboard.setAckExpiryList(list);

                    } else if (resultSetIndex == 7) {
                        List<DepartmentWorkmenDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            DepartmentWorkmenDTO dto = new DepartmentWorkmenDTO();
                            dto.setContractorName(rs.getString("ContractorName"));
                            dto.setDepartmentName(rs.getString("DepartmentName"));
                            dto.setWorkmenCount(rs.getInt("WorkmenCount"));
                            list.add(dto);
                        }
                        dashboard.setContractorDeptWorkmenList(list);

                    } else if (resultSetIndex == 8) {
                        List<BusinessTypePEDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            BusinessTypePEDTO dto = new BusinessTypePEDTO();
                            dto.setBusinessType(rs.getString("BusinessType"));
                            dto.setPeCount(rs.getInt("PECount"));
                            list.add(dto);
                        }
                        dashboard.setBusinessTypePEList(list);

                    } else if (resultSetIndex == 9) {
                        List<PEContractorDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            PEContractorDTO dto = new PEContractorDTO();
                            dto.setPeName(rs.getString("PEName"));
                            dto.setContractorCount(rs.getInt("ContractorCount"));
                            list.add(dto);
                        }
                        dashboard.setPeContractorList(list);
                    }else if (resultSetIndex == 10) {
                        List<PlantWorkmenDTO> list = new ArrayList<>();
                        while (rs.next()) {
                            PlantWorkmenDTO dto = new PlantWorkmenDTO();
                            dto.setPlantName(rs.getString("PlantName"));
                            dto.setContractorCount(rs.getInt("ContractorCount"));
                            dto.setActiveCount(rs.getInt("WorkmenCount"));
                            list.add(dto);
                        }
                        dashboard.setPlantContrWorkmenList(list);
                    }
                }

                resultSetIndex++;
                hasResults = cs.getMoreResults();
            }

            return null;
        });

        return dashboard;
    }

    @Override
    public List<WorkOrderDTO> getWorkmenByWO(long woId, String contractorId) {
        List<WorkOrderDTO> list = new ArrayList<>();

        String query = "SELECT gpm.GatePassId, gpm.AadharNumber, " +
                "CONCAT(COALESCE(gpm.FirstName, ''), ' ', COALESCE(gpm.LastName, '')) AS FullName " +
                "FROM GATEPASSMAIN gpm " +
                "WHERE gpm.WorkorderId = ? " +
                "AND gpm.ContractorId = ? " +
                "AND gpm.GatePassStatus = 4 " +
                "AND gpm.GatePassTypeId IN ('1','2','12','15')";

        SqlRowSet rs = jdbcTemplate.queryForRowSet(query, woId, contractorId);

        while (rs.next()) {
            WorkOrderDTO dto = new WorkOrderDTO();
            dto.setGatepassId(rs.getString("GatePassId"));
            dto.setAadharNumber(rs.getString("AadharNumber"));
            dto.setFullname(rs.getString("FullName"));
            list.add(dto);
        }

        return list;
    }
}