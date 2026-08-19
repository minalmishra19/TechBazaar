package com.app.TechBazaar.Controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.app.TechBazaar.DTO.ProductDto;
import com.app.TechBazaar.Model.Orders;
import com.app.TechBazaar.Model.Orders.OrderStatus;
import com.app.TechBazaar.Model.ProductCategory;
import com.app.TechBazaar.Model.Products;
import com.app.TechBazaar.Model.Users;
import com.app.TechBazaar.Repository.OrderRepository;
import com.app.TechBazaar.Repository.ProductCategoryRepository;
import com.app.TechBazaar.Repository.ProductRepository;
import com.app.TechBazaar.Service.OrderService;
import com.app.TechBazaar.Service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/Seller")
public class SellerController {
	
	@Autowired
	private HttpSession session;
	
	@Autowired
	private ProductService productService;
	
	@Autowired
	private ProductCategoryRepository productCategoryRepo;
	
	@Autowired
	private ProductRepository productRepo;
	
	@Autowired
	private OrderRepository orderRepo;
	
	@Autowired
	private OrderService orderService;
	
	@GetMapping("/Dashboard")
	public String ShowDashboard(Model model)
	{
		Users seller = (Users) session.getAttribute("loggedInSeller");
		if (seller==null) {
			return "redirect:/Login";
		}
		model.addAttribute("totalProducts", productRepo.countBySeller(seller));
		model.addAttribute("totalOrders", orderRepo.countBySeller(seller));
		model.addAttribute("completedOrders", orderRepo.countBySellerAndOrderStatus(seller, OrderStatus.DELIVERED));
		model.addAttribute("cancelledOrders", orderRepo.countBySellerAndOrderStatus(seller, OrderStatus.CANCELLED));
		
		List<Orders> recentOrders = orderRepo.findTop5BySellerOrderByOrderedAtDesc(seller); 
		model.addAttribute("recentOrders", recentOrders);
		
		model.addAttribute("topProduct", orderRepo.getTopSellingProductBySeller(seller));
		model.addAttribute("monthlyRevenue", orderRepo.getCurrentMonthRevenueBySeller(seller));
		model.addAttribute("totalRevenue", orderRepo.getTotalRevenueBySeller(seller));
		model.addAttribute("inStockRevenue", productRepo.getTotalInStockRevenueBySeller(seller));
		
		return "Seller/Dashboard";
	}
	
	@GetMapping("/AddProduct")
	public String ShowAddProduct(Model model)
	{
		if (session.getAttribute("loggedInSeller")==null) {
			return "redirect:/Login";
		}
		List<ProductCategory> categories = productCategoryRepo.findAll();
				
		model.addAttribute("categories", categories);
		model.addAttribute("productDto", new ProductDto());
		return "Seller/AddProduct";
	}
	
	@PostMapping("/AddProduct")
	public String AddProduct(@ModelAttribute("productDto") ProductDto dto, @RequestParam("productMultiImages") MultipartFile[] productImages,  RedirectAttributes attributes)	
	{
		try {
			Users seller = (Users) session.getAttribute("loggedInSeller");
			System.err.println(productImages[0].getOriginalFilename());
			
			productService.saveProduct(dto, productImages, seller);
			attributes.addFlashAttribute("msg", "Product Successfully Added!");
			return "redirect:/Seller/AddProduct";
			
		} catch (Exception e) {
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Seller/AddProduct";
		}	
	}
	
	@GetMapping("/ManageProduct")
	public String ShowManageProduct(Model model)
	{
		if (session.getAttribute("loggedInSeller")==null) {
			return "redirect:/Login";
		}
		Users seller = (Users) session.getAttribute("loggedInSeller");
		List<Products> products = productRepo.findAllBySeller(seller);
		model.addAttribute("products", products);
		return "Seller/ManageProduct";
	}
	
	@GetMapping("/ProductVisibility/{id}")
	public String ProductVisibility(@PathVariable long id)
	{
		productService.ProductVisibility(id);
		return "redirect:/Seller/ManageProduct";
	}
	
	@GetMapping("/ManageOrders")
	public String ShowManageOrders(@RequestParam(value = "selectedStatus", required = false) OrderStatus orderStatus, Model model)
	{
		Users user = (Users) session.getAttribute("loggedInSeller");
		if (user==null) {
			return "redirect:/Login";
		}
		if (orderStatus!=null) {
			List<Orders> orders = orderRepo.findAllBySellerAndOrderStatus(user, orderStatus);
			model.addAttribute("orders", orders.reversed());
		}else
		{
			List<Orders> orders = orderRepo.findAllBySeller(user);
			model.addAttribute("orders", orders.reversed());
		}
		model.addAttribute("orderStatus", Orders.OrderStatus.values());
		return "Seller/ManageOrders";
	}
	
	@GetMapping("/UpdateOrderStatus/{id}")
	public String UpdateOrderStatus(@PathVariable("id") long id, RedirectAttributes attributes)
	{
		try {
			
			attributes.addFlashAttribute("msg", "Order Successfully "+orderService.updateOrderStatus(id));
		
		} catch (Exception e) {
			System.err.println(e.getMessage());
		}
		return "redirect:/Seller/ManageOrders";
	}
	
	@GetMapping("/CancelOrder/{id}")
	public String CancelOrder(@PathVariable("id") long id, RedirectAttributes attributes)
	{
		try {
			orderService.cancelOrder(id);
			attributes.addFlashAttribute("msg", "Order cancelled successfully");
			return "redirect:/Seller/ManageOrders";
		} catch (Exception e) {
			
			e.printStackTrace();
			attributes.addFlashAttribute("msg", e.getMessage());
			return "redirect:/Seller/ManageOrders";
		}
		
	}
	
	
	@GetMapping("/Logout")
	public String Logout()
	{
		session.invalidate();
		return "redirect:/Login";
	}
}
