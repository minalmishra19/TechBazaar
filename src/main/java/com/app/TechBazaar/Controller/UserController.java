package com.app.TechBazaar.Controller;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.app.TechBazaar.DTO.SavedAddressDto;
import com.app.TechBazaar.Model.SavedAddress;
import com.app.TechBazaar.Model.Users;
import com.app.TechBazaar.Repository.SavedAddressRepository;
import com.app.TechBazaar.Service.SavedAddressService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/User")
public class UserController {
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private SavedAddressService savedAddressService;
	
	@Autowired
	private SavedAddressRepository addressRepo;
	
	@GetMapping("/")
	public String showDashboard()
	{
		if (session.getAttribute("loggedInUser")==null) {
			return "redirect:/Login";
		}
		return "index";
	}
	
	
	@GetMapping("/Profile")
	public String ShowProfile()
	{
		if (session.getAttribute("loggedInUser")==null) {
			return "redirect:/Login";
		}
		return "User/Profile";
	}
	
	@GetMapping("/ManageAddress")
	public String ShowManageAddress(Model model)
	{
		if (session.getAttribute("loggedInUser")==null) {
			return "redirect:/Login";
		}
		model.addAttribute("savedAddressDto", new SavedAddressDto());
		Users user = (Users) session.getAttribute("loggedInUser");
		
		List<SavedAddress> savedAddresses =  addressRepo.findAllByUser(user);
		model.addAttribute("savedAddresses", savedAddresses);
		return "User/ManageAddress";
	}
	
	@PostMapping("/ManageAddress")
	public String AddNewAddress(@ModelAttribute("savedAddressDto") SavedAddressDto dto)
	{
		try {
			Users user = (Users) session.getAttribute("loggedInUser");
			savedAddressService.saveNewAddress(dto, user);
			return "redirect:/User/ManageAddress";
		} catch (Exception e) {
			return "redirect:/User/ManageAddress";
		}
	}
	
	@GetMapping("/ChangePassword")
	public String ShowChangePassword()
	{
		if (session.getAttribute("loggedInUser")==null) {
			return "redirect:/Login";
		}
		return "User/ChangePassword";
	}
	
	@GetMapping("/logout")
	public String Logout()
	{
		session.invalidate();
		return "redirect:/Login";
	}
}
