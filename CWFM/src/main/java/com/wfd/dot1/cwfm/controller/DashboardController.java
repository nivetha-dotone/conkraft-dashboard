package com.wfd.dot1.cwfm.controller;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import com.wfd.dot1.cwfm.dto.DashboardDTO;
import com.wfd.dot1.cwfm.dto.PlantWorkmenDTO;
import com.wfd.dot1.cwfm.dto.WorkOrderDTO;
import com.wfd.dot1.cwfm.enums.UserRole;
import com.wfd.dot1.cwfm.pojo.MasterUser;
import com.wfd.dot1.cwfm.service.CommonService;
import com.wfd.dot1.cwfm.service.DashboardService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
@Controller
@RequestMapping("/dashboard")
public class DashboardController {
	@Autowired
	CommonService commonService;
	
	@Autowired
	DashboardService service;
	

    @GetMapping("/dashboardPage")
    public String dashboardPage(HttpServletRequest request,HttpServletResponse response,Model model) {

        

        HttpSession session = request.getSession(false); // Use `false` to avoid creating a new session
        MasterUser user = (MasterUser) (session != null ? session.getAttribute("loginuser") : null);
        String role = user.getRoleName().toUpperCase();
        String result=null;
        if (role.contains(UserRole.CONTRACTORSUPERVISOR.getName())) {
        	
        	DashboardDTO dashboard = service.getDashboard(user);
            model.addAttribute("dashboard", dashboard);

            result = "dashboard/csDashboard";
        }else  {
        	DashboardDTO dashboard = service.getDashboard(user);
            model.addAttribute("dashboard", dashboard);
        	result = "dashboard/managerDashboard";
        	
        }
        return result;
        
        
        
    }

    /* CHART DATA */
    @GetMapping("/getDashboardCharts")
    @ResponseBody
    public Map<String, Object> getCharts(HttpServletRequest request,HttpServletResponse response) {

    	  HttpSession session = request.getSession(false); // Use `false` to avoid creating a new session
          MasterUser user = (MasterUser) (session != null ? session.getAttribute("loginuser") : null);

        DashboardDTO dto = service.getDashboard(user);

        Map<String, Object> map = new HashMap<>();

        /* 🔵 PLANT CHART (DYNAMIC) */
        List<String> plantLabels = new ArrayList<>();
        List<Integer> plantData = new ArrayList<>();

        for (PlantWorkmenDTO p : dto.getPlantWorkmenList()) {
            plantLabels.add(p.getPlantName());
            plantData.add(p.getActiveCount());
        }

        map.put("plantLabels", plantLabels);
        map.put("plantData", plantData);

        /* 🟣 STATUS CHART (example using your KPIs) */
        map.put("statusLabels", List.of("Active", "LL", "WC", "ESIC"));
        map.put("statusData", List.of(
                dto.getActiveWorkmen(),
                dto.getActiveLL(),
                dto.getActiveWC(),
                dto.getActiveESIC()
        ));

        return map;
    }

    /* POPUP */
    @GetMapping("/getWorkmenByWO")
    @ResponseBody
    public List<WorkOrderDTO> getWorkmenByWO(long woId,String contractorId) {

        List<WorkOrderDTO> list = service.getWorkmenByWO(woId,contractorId);

        return list;
    }
}
