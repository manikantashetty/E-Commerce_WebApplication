package com.ecomerce.controller;

import java.io.IOException;
import java.security.Principal;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecomerce.model.Cart;
import com.ecomerce.model.Category;
import com.ecomerce.model.OrderRequest;
import com.ecomerce.model.ProductOrder;
import com.ecomerce.model.UserDtls;
import com.ecomerce.model.Wishlist;
import com.ecomerce.repository.ProductRepository;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.service.CartService;
import com.ecomerce.service.CategoryService;
import com.ecomerce.service.OrderService;
import com.ecomerce.service.ProductService;
import com.ecomerce.service.UserService;
import com.ecomerce.service.WishlistService;
import com.ecomerce.util.CommonUtils;
import com.ecomerce.util.OrderStatus;
import com.razorpay.RazorpayClient;

@Controller
@RequestMapping("/user")
public class UserController {

	@Autowired
	private CategoryService categoryService;
	@Autowired
	private ProductService productService;
	@Autowired
	public ProductRepository productRepository;
	@Autowired
	private UserService userService;
	@Autowired
	private UserRepository userRepository;
	@Autowired
	private CartService cartService;
	@Autowired
	private OrderService orderService;
	@Autowired
	private CommonUtils commonUtils;
	@Autowired
	private PasswordEncoder passwordEncoder;
	@Autowired
	private WishlistService wishlistService;
	@Value("${razorpay.key.id}")
	private String razorpayKeyId;
	
	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countCart = cartService.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
			 List<Wishlist> wishlist = wishlistService.listByUser(userDtls.getId());
			    Set<Integer> wishlistIds = wishlist.stream().map(w -> w.getProduct().getId()).collect(Collectors.toSet());
			    m.addAttribute("wishlistIds", wishlistIds);
		}
		List<Category> allActiveCategories = categoryService.getAllActiveCategory();
		m.addAttribute("allActiveCategories", allActiveCategories);
	}

	@GetMapping("/home")
	public String home(RedirectAttributes ra) {
		return "redirect:/";
	}

	@GetMapping("/addCart")
	public String addToCart(@RequestParam Integer pid, @RequestParam Integer uid, RedirectAttributes ra) {
		Cart saveCart = cartService.saveCart(pid, uid);

		if (ObjectUtils.isEmpty(saveCart)) {
			ra.addFlashAttribute("addtocartERRORmsg", "Failed to add product to cart. Please try again.");
		} else {
			ra.addFlashAttribute("addtocartSUCCESSmsg", "Product added to cart successfully!");
		}
		return "redirect:/details_products/" + pid;
	}

	@GetMapping("/cart")
	public String loadCartPage(Principal p, Model m) {

		String email = p.getName();
		UserDtls userDtls = userService.getUserByEmail(email);

		UserDtls user = getLoggedInUserDetails(p);
		List<Cart> carts = cartService.getCartsByUser(userDtls.getId());
		m.addAttribute("carts", carts);
		if (carts.size() > 0) {
			Double totalOrderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
			m.addAttribute("totalOrderPrice", totalOrderPrice);
		}
		return "/user/cart";

	}

	private UserDtls getLoggedInUserDetails(Principal p) {
		String email = p.getName();
		UserDtls userDtls = userService.getUserByEmail(email);
		return userDtls;

	}

	@GetMapping("/cartQuantityUpdate")
	public String updateCartQuantity(@RequestParam String sy, @RequestParam Integer cid) {

		cartService.updateQuantity(sy, cid);
		return "redirect:/user/cart";
	}

	@GetMapping("/orders")
	public String orderPage(Principal p, Model m) {
	    UserDtls user = getLoggedInUserDetails(p);
	    List<Cart> carts = cartService.getCartsByUser(user.getId());
	    m.addAttribute("carts", carts);

	    if (carts.size() > 0) {
	        Double orderPrice = carts.get(carts.size() - 1).getTotalOrderPrice();
	        Double totalOrderPrice = orderPrice + 250 + 100; // delivery + tax
	        m.addAttribute("orderPrice", orderPrice);
	        m.addAttribute("totalOrderPrice", totalOrderPrice);
	    }

	    // ✅ Inject Razorpay key into model
	    m.addAttribute("razorpayKey", "rzp_test_Re8UmjndxoJwoZ");

	    return "/user/order"; // this loads your orders.html
	}


	@PostMapping("/save-order")
	public String saveOrder(@ModelAttribute OrderRequest request, Principal p, Model m) throws Exception {
//		System.out.println(request);
		UserDtls user = getLoggedInUserDetails(p);
		orderService.saveOrder(user.getId(), request);
		m.addAttribute("orderSuccessMsg", "Your order has been placed successfully!");
		return "/user/order";
	}

	@GetMapping("/user-orders")
	public String myOrder(Model m, Principal p) {
		UserDtls loginUser = getLoggedInUserDetails(p);
		List<ProductOrder> orders = orderService.getOrdersByUser(loginUser.getId());
		m.addAttribute("orders", orders);
		return "/user/my_orders";

	}

	@GetMapping("/update-status")
	public String updateOrderStatus(@RequestParam Integer id, @RequestParam Integer st, RedirectAttributes ra)
			throws Exception {

		OrderStatus[] values = OrderStatus.values();
		String status = null;

		for (OrderStatus orderSt : values) {
			if (orderSt.getId().equals(st)) {
				status = orderSt.getName();
			}
		}
		ProductOrder updateOrder = orderService.updateOrderStatus(id, status);
		commonUtils.sendMailForProductOrder(updateOrder, status);

		// 💳 Auto Refund if Online Payment
		if ("ONLINE".equalsIgnoreCase(updateOrder.getPaymentType())) {
		    refundPayment(updateOrder.getOrderId());
		}
		if (!ObjectUtils.isEmpty(updateOrder)) {
			ra.addFlashAttribute("updateOrderSuccessMsg", "Order status updated successfully!");
		} else {
			ra.addFlashAttribute("updateOrderErrorMsg", "Failed to update order status. Please try again.");
		}
		System.out.println("values:" + values);
		return "redirect:/user/user-orders";
	}

	@GetMapping("/profile")
	public String profile(Model model, Principal principal) {
		// ✅ Get current logged-in user’s email from Spring Security
		String email = principal.getName();

		// ✅ Fetch user details from database
		UserDtls user = userRepository.findByEmail(email);

		// ✅ Add user to the model for Thymeleaf
		model.addAttribute("user", user);

		return "/user/profile";
	}

	@PostMapping("/update-profile")
	public String updateProfile(@ModelAttribute UserDtls user, RedirectAttributes ra, @RequestParam MultipartFile img)
			throws IOException {
		UserDtls updateUserProfile = userService.updateUserProfile(user, img);
		if (!ObjectUtils.isEmpty(updateUserProfile)) {
			ra.addFlashAttribute("updateProfileSuccessMsg", "Profile updated successfully!");
		} else {
			ra.addFlashAttribute("updateProfileErrorMsg", "Failed to update profile. Please try again.");
		}
		return "redirect:/user/profile";
	}

	@PostMapping("/change-password")
	public String changePassword(@RequestParam String newPassword, @RequestParam String currentPassword, Principal p,
			RedirectAttributes ra) {
		UserDtls loggedInUserDetails = getLoggedInUserDetails(p);

		boolean matches = passwordEncoder.matches(currentPassword, loggedInUserDetails.getPassword());

		if (matches) {
			String encodePassword = passwordEncoder.encode(newPassword);
			loggedInUserDetails.setPassword(encodePassword);
			UserDtls updateUser = userService.updateUser(loggedInUserDetails);
			if (ObjectUtils.isEmpty(updateUser)) {

			} else {
				ra.addFlashAttribute("changePasswordSuccessMsg", "Password changed successfully!");
			}
		} else {
			ra.addFlashAttribute("changePasswordErrorMsg", "Current password is incorrect. Please try again.");
		}
		return "redirect:/user/profile";
	}
	@GetMapping("/wishlist")
	public String showWishlist(Principal principal, Model model) {
	    if (principal == null) return "redirect:/signin";
	    UserDtls user = userService.getUserByEmail(principal.getName());
	    model.addAttribute("wishlist", wishlistService.listByUser(user.getId()));
	    return "user/wishlist";
	}

	private void refundPayment(String orderId) {
	    try {
	        RazorpayClient razorpay = new RazorpayClient("rzp_test_xxxxxxxxxxx", "your_secret_here");

	        // Find payment linked to the order (demo version)
	        // In real flow, store payment_id from handler
	        // For now simulate refund

	        JSONObject refundRequest = new JSONObject();
	        refundRequest.put("amount", 10000); // refund ₹100 for test
	        refundRequest.put("speed", "optimum");

	        razorpay.payments.refund("pay_xxxxxxx", refundRequest);
	        System.out.println("✅ Refund initiated for order: " + orderId);
	    } catch (Exception e) {
	        e.printStackTrace();
	    }
	}

}
