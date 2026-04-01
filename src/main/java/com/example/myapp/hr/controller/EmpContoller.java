package com.example.myapp.hr.controller;

import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.myapp.hr.model.Emp;
import com.example.myapp.hr.service.IEmpService;

@Controller
public class EmpContoller {
	@Autowired
	IEmpService empService;
	
	@GetMapping({"/hr/count", "/hr/cnt"})
	public String empCount(@RequestParam(value="deptid", required=false, defaultValue="0")int deptid, Model model) {
		if (deptid == 0) {
			model.addAttribute("count", empService.getEmpCount());
		} else {
			model.addAttribute("count", empService.getEmpCount(deptid));
		}
		return "hr/count";
	}
	
	@GetMapping("/hr/list")
	public String getAllEmps(Model model) {
		List<Map<String, Object>> empList = empService.getEmpListMap();
		model.addAttribute("empList",empList);
		return "hr/list";
	}
	
	@GetMapping("/hr/{employeeId}")
	public String getEmpInfo(@PathVariable int employeeId, Model model) {
		try {
			Map<String, Object> emp = empService.getEmpInfoMap(employeeId);
			model.addAttribute("emp", emp);
		} catch (EmptyResultDataAccessException e) {
			throw new RuntimeException("사원이 없습니다.");
		}
		return "hr/view";
	}
	
	@GetMapping("/hr/insert")
	public String insertEmp(Model model) {
		model.addAttribute("jobList", empService.getAllJobId());
		model.addAttribute("managerList", empService.getAllManagerId());
		model.addAttribute("deptList", empService.getAllDeptId());
		return "hr/insertform";
	}
	
	@PostMapping("/hr/insert")
	public String insertEmp(Emp emp, RedirectAttributes redirectAttrs) {
		try {
			empService.insertEmp(emp);
			redirectAttrs.addFlashAttribute("message", emp.getEmployeeId() + "번 사원정보가 입력되었습니다");
		} catch(RuntimeException e) {
			redirectAttrs.addFlashAttribute("message", e.getMessage());
		}
		return "redirect:/hr/list";
	}
	
	@GetMapping("/hr/update")
	public String updateEmp(int empid, Model model) {
		model.addAttribute("emp", empService.getEmpInfoMap(empid));
		model.addAttribute("jobList", empService.getAllJobId());
		model.addAttribute("managerList", empService.getAllManagerId());
		model.addAttribute("deptList", empService.getAllDeptId());
		return "hr/updateform";
	}
	
	@PostMapping("/hr/update")
	public String updateEmp(Emp emp, RedirectAttributes redirectAttributes) {
		try {
			empService.updateEmp(emp);
			redirectAttributes.addFlashAttribute("message", emp.getEmployeeId()+"번 사원의 정보가 수정되었습니다.");
		}catch(RuntimeException e) {
			redirectAttributes.addFlashAttribute("message", e.getMessage());
		}
		return "redirect:/hr/" + emp.getEmployeeId();
	}
	
	@GetMapping("/hr/delete")
	public String deleteEmp(int empid, Model model) {
		model.addAttribute("emp",empService.getEmpInfoMap(empid));
		return "hr/deleteform";
	}
	
	@PostMapping("/hr/delete")
	public String deleteEmp(int empid, String email, RedirectAttributes redAttr, Model model) {
		try {
			int deleteRow = empService.deleteEmp(empid, email);
			if(deleteRow > 0 ) {
				redAttr.addFlashAttribute("message", empid+"번 사원의 정보가 삭제되었습니다.");
				return "redirect:/hr/list";
			} else {
				model.addAttribute("message", "ID 또는 Email이 다릅니다.");
				model.addAttribute("emp", empService.getEmpInfoMap(empid));
				return "hr/deleteform";
			}
		} catch (RuntimeException e) {
			model.addAttribute("message", e.getMessage());
			model.addAttribute("emp", empService.getEmpInfoMap(empid));
		}
		return "hr/deleteform";
	}
	
	@ExceptionHandler({RuntimeException.class})
	public String runtimeException(HttpServletRequest request, Exception ex, Model model) {
		model.addAttribute("exception", ex);
		model.addAttribute("url",request.getRequestURI());
		return "error/runtime";
	}
}