package com.ecomerce.controller;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.domain.Page;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ecomerce.model.Category;
import com.ecomerce.model.Product;
import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.ProductRepository;
import com.ecomerce.service.CartService;
import com.ecomerce.service.CategoryService;
import com.ecomerce.service.ProductService;
import com.ecomerce.service.UserService;
import com.ecomerce.util.CommonUtils;

import java.security.Principal;
import java.util.Set;
import java.util.stream.Collectors;

import com.ecomerce.model.Wishlist;
import com.ecomerce.service.WishlistService;


import jakarta.servlet.http.HttpServletRequest;

@Controller
public class Home_Controller {

	@Autowired
	private CategoryService categoryService;
	@Autowired
	private ProductService productService;
	@Autowired
	public ProductRepository productRepository;
	@Autowired
	private UserService userService;
	@Autowired
	private CommonUtils commonUtils;
	@Autowired
	private BCryptPasswordEncoder passwordEncoder;
	@Autowired
	private CartService cartService;
	@Autowired
	private CategoryService categoryRepository;
	@Autowired
	private WishlistService wishlistService;


	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countCart = cartService.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		} else {
			m.addAttribute("user", null);
		}

		List<Category> allActiveCategories = categoryService.getAllActiveCategory();
		m.addAttribute("allActiveCategories", allActiveCategories);
	}

//	@GetMapping("/")
//	public String index(Model model) {
//		List<Category> categories = categoryService.getAllCategory();
//		System.out.println("Categories: " + categories);
//		model.addAttribute("categories", categories);
//		return "index";
//	}
	@GetMapping("/")
	public String index(Model model, Principal principal) {
	    model.addAttribute("categories", categoryService.getAllCategory());

	    Map<String, List<Product>> topProductsByCategory = productService.getTopProductsByCategory();
	    model.addAttribute("topProductsByCategory", topProductsByCategory);

	    if (principal != null) {
	        UserDtls user = userService.getUserByEmail(principal.getName());
	        model.addAttribute("user", user);

	        List<Wishlist> wishlist = wishlistService.listByUser(user.getId());
	        Set<Integer> wishlistIds = wishlist.stream()
	                .map(w -> w.getProduct().getId())
	                .collect(Collectors.toSet());
	        model.addAttribute("wishlistIds", wishlistIds);
	    }

	    return "index";
	}


	@GetMapping("/signin")
	public String login() {
		return "login";
	}

	@GetMapping("/register")
	public String registerPage(Model model) {
		model.addAttribute("user", new UserDtls());
		return "register"; // your register.html template
	}

//	@GetMapping("/products")
//	public String products(Model model) {
//		model.addAttribute("categories", categoryService.getAllActiveCategory());
//		model.addAttribute("products", productService.getAllActiveProducts());
//		return "products";
//	}
//	@GetMapping("/products")
//	public String products(@RequestParam(defaultValue = "0") int page,
//	                       @RequestParam(defaultValue = "8") int size,
//	                       Model model) {
//
//	    Page<Product> productPage = productService.getAllActiveProductsPagination(page, size);
//
//	    model.addAttribute("categories", categoryService.getAllActiveCategory());
//	    model.addAttribute("products", productPage.getContent());
//	    model.addAttribute("currentPage", page);
//	    model.addAttribute("totalPages", productPage.getTotalPages());
//
//	    return "products";
//	}
//	@GetMapping("/products")
//	public String products(@RequestParam(defaultValue = "0") int page, 
//	                       @RequestParam(defaultValue = "12") int size,
//	                       Model model) {
//
//	    Page<Product> productPage = productService.getAllActiveProductsPagination(page, size);
//
//	    model.addAttribute("categories", categoryService.getAllActiveCategory());
//	    model.addAttribute("products", productPage.getContent());
//	    model.addAttribute("currentPage", page);
//	    model.addAttribute("totalPages", productPage.getTotalPages());
//
//	    return "products";
//	}

	@GetMapping("/products")
	public String products(@RequestParam Map<String, String> params, Model model, Principal principal) {
	    // Number of products per category per page
	    int pageSize = 16;
	    Map<Integer, Integer> categoryPageMap = new HashMap<>();

	    params.forEach((key, value) -> {
	        if (key.startsWith("cat") && key.endsWith("Page")) {
	            try {
	                String idStr = key.substring(3, key.length() - 4);
	                int categoryId = Integer.parseInt(idStr);
	                int pageNo = Integer.parseInt(value);
	                categoryPageMap.put(categoryId, pageNo);
	            } catch (NumberFormatException ex) {
	                System.out.println("Invalid category page parameter: " + key + "=" + value);
	            }
	        }
	    });

	    List<Category> allCategories = categoryService.getAllActiveCategory();
	    Map<Integer, Object> categoryWiseProducts = productService.getProductsByCategoryPagination(categoryPageMap, pageSize);

	    model.addAttribute("categories", allCategories);
	    model.addAttribute("categoryWiseProducts", categoryWiseProducts);

	    // ✅ Add wishlistIds for logged-in users
	    if (principal != null) {
	        UserDtls user = userService.getUserByEmail(principal.getName());
	        List<Wishlist> wishlist = wishlistService.listByUser(user.getId());
	        Set<Integer> wishlistIds = wishlist.stream()
	                .map(w -> w.getProduct().getId())
	                .collect(Collectors.toSet());
	        model.addAttribute("wishlistIds", wishlistIds);
	    }

	    return "products";
	}





	@GetMapping("/details_products/{id}")
	public String product_details(@PathVariable int id, Model model) {
		Product product = productService.getProductById(id);
		model.addAttribute("product", product);
		return "product_details";
	}

	@PostMapping("/registerUser")
	public String registerUser(@ModelAttribute UserDtls user, @RequestParam("img") MultipartFile file,
			RedirectAttributes ra) throws IOException {

		String imageName = file.isEmpty() ? "default.png" : file.getOriginalFilename();
		user.setProfileImage(imageName);

		UserDtls registeredUser = userService.registerUser(user);

		if (!ObjectUtils.isEmpty(registeredUser)) {

			if (!file.isEmpty()) {
				File saveFile = new ClassPathResource("static/img").getFile();
				Path runtimePath = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img"
						+ File.separator + file.getOriginalFilename());

				Path sourcePath = Paths.get("src/main/resources/static/img/profile_img/" + file.getOriginalFilename());

				Files.createDirectories(runtimePath.getParent());
				Files.createDirectories(sourcePath.getParent());

				Files.copy(file.getInputStream(), runtimePath, StandardCopyOption.REPLACE_EXISTING);

				try (InputStream is = file.getInputStream()) {
					Files.copy(is, sourcePath, StandardCopyOption.REPLACE_EXISTING);
				}

				System.out.println("File saved to:");
				System.out.println(" - " + runtimePath);
				System.out.println(" - " + sourcePath);
			}

			ra.addFlashAttribute("registersuccessmsg", "Registration Successful!! Please Login...");

		} else {
			ra.addFlashAttribute("registererrormsg", "Something went wrong on server!! Please try again...");
		}

		return "redirect:/register";
	}
	// Forgot Password Code

	@GetMapping("/forgot-password")
	public String showForgotPassword() {
		return "forgot_password.html";
	}

	@PostMapping("/forgot-password")
	public String processForgotPassword(@RequestParam String email, RedirectAttributes ra, HttpServletRequest request) {

		UserDtls userByEmail = userService.getUserByEmail(email);
		if (ObjectUtils.isEmpty(userByEmail)) {
			ra.addFlashAttribute("resetemailERRORmsg", "Email id does not exist!!");
		} else {
			String resetToken = UUID.randomUUID().toString();
			userService.updateUserResetToken(email, resetToken);
//			Generate URL:  http://localhost:8080/reset-password?token=hjjggjcjgcjgcjgcgj
//			String url=CommonUtils.generateUrl(request);
//			Boolean sendMail = CommonUtils.sendMail();
			// generate and store token already done via
			// userService.updateUserResetToken(email, resetToken)
			Boolean sendMail = commonUtils.sendMail(email, resetToken, request);

			if (sendMail) {
				ra.addFlashAttribute("resetemailSUCCESSmsg", "Password reset link has been sent to your email id!!");
			} else {
				ra.addFlashAttribute("resetemailERRORmsg", "Failed to send email. Please try again later.");
			}
		}
		return "redirect:/forgot-password";
	}

//	reset password

	@GetMapping("/reset-password")
	public String showResetPassword(@RequestParam String token, RedirectAttributes ra, Model m) {

		UserDtls userByToken = userService.getUserByToken(token);

		if (userByToken == null) {
			m.addAttribute("invalidtokenERRORmsg", "Invalid Token!! Or Token Expired!!");
			return "message";
		}
		m.addAttribute("token", token);
		return "reset_password";
	}

	@PostMapping("/reset-password")
	public String resetPassword(@RequestParam String token, @RequestParam String password, RedirectAttributes ra,
			Model m) {

		UserDtls userByToken = userService.getUserByToken(token);
		if (userByToken == null) {
			m.addAttribute("invalidtokenERRORmsg", "Invalid Token!! Or Token Expired!!! ");
			return "message";
		} else {
			userByToken.setPassword(passwordEncoder.encode(password));
			userByToken.setToken(null);
			userService.updateUser(userByToken);
			m.addAttribute("resetpasswordSUCCESSmsg", "Password Reset Successful!! Please Login with new Password.");
			return "message";
		}
	}

//	@GetMapping("/search")
//	public String searchProduct(@RequestParam String ch, Model m) {
//		List<Product> searchProduct = productService.searchProducts(ch);
//		m.addAttribute("products", searchProduct);
//		return "products";
//	}
//	@GetMapping("/search")
//	public String searchProduct(@RequestParam String ch, Model m) {
//	    List<Product> searchProduct = productService.searchProducts(ch);
//	    List<Category> categorie = categoryRepository.getAllActiveCategory();
//	    m.addAttribute("categories", categorie);
//	    m.addAttribute("products", searchProduct);
//	    return "products";
//	}
//	@GetMapping("/search")
//	public String searchProduct(@RequestParam("ch") String ch, Model m) {
//	    List<Product> searchProduct = productService.searchProducts(ch);
//	    List<Category> categories = categoryRepository.getAllActiveCategory();
//	    m.addAttribute("categories", categories);
//	    m.addAttribute("products", searchProduct);
//	    m.addAttribute("searchTerm", ch);
//	    return "searchedproduct";
//	}

//	@GetMapping("/search")
//	public String searchProduct(@RequestParam("ch") String ch,
//	                            @RequestParam(defaultValue = "0") int page,
//	                            @RequestParam(defaultValue = "12") int size,
//	                            Model model) {
//
//	    Page<Product> productPage = productService.searchProductsPagination(ch, page, size);
//
//	    model.addAttribute("products", productPage.getContent());
//	    model.addAttribute("searchTerm", ch);
//	    model.addAttribute("currentPage", page);
//	    model.addAttribute("totalPages", productPage.getTotalPages());
//
//	    return "searchedproduct";
//	}
	@GetMapping("/search")
	public String searchProduct(@RequestParam("ch") String ch,
	                            @RequestParam(defaultValue = "0") int page,
	                            @RequestParam(defaultValue = "12") int size,
	                            Model model,
	                            Principal principal) {

	    Page<Product> productPage = productService.searchProductsPagination(ch, page, size);

	    model.addAttribute("products", productPage.getContent());
	    model.addAttribute("searchTerm", ch);
	    model.addAttribute("currentPage", page);
	    model.addAttribute("totalPages", productPage.getTotalPages());

	    // ✅ Add wishlistIds for logged-in users
	    if (principal != null) {
	        UserDtls user = userService.getUserByEmail(principal.getName());
	        List<Wishlist> wishlist = wishlistService.listByUser(user.getId());
	        Set<Integer> wishlistIds = wishlist.stream()
	                .map(w -> w.getProduct().getId())
	                .collect(Collectors.toSet());
	        model.addAttribute("wishlistIds", wishlistIds);
	    }

	    return "searchedproduct";
	}




}