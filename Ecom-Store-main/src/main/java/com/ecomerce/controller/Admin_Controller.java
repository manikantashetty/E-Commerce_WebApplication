package com.ecomerce.controller;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.Principal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;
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
import com.ecomerce.model.ProductOrder;
import com.ecomerce.model.UserDtls;
import com.ecomerce.repository.ProductOrderRepository;
import com.ecomerce.repository.ProductRepository;
import com.ecomerce.repository.UserRepository;
import com.ecomerce.service.CartService;
import com.ecomerce.service.CategoryService;
import com.ecomerce.service.OrderService;
import com.ecomerce.service.ProductService;
import com.ecomerce.service.UserService;
import com.ecomerce.util.CommonUtils;
import com.ecomerce.util.OrderStatus;

@Controller
public class Admin_Controller {

	@Autowired
	private CategoryService categoryService;
	@Autowired
	private ProductService productService;
	@Autowired
	public ProductRepository productRepository;
	@Autowired
	public UserRepository userRepository;
	@Autowired
	public ProductOrderRepository orderRepository;
	@Autowired
	private UserService userService;
	@Autowired
	private CartService cartService;
	@Autowired
	private OrderService orderService;
	@Autowired
	private CommonUtils commonUtils;

	@ModelAttribute
	public void getUserDetails(Principal p, Model m) {
		if (p != null) {
			String email = p.getName();
			UserDtls userDtls = userService.getUserByEmail(email);
			m.addAttribute("user", userDtls);
			Integer countCart = cartService.getCountCart(userDtls.getId());
			m.addAttribute("countCart", countCart);
		}
		List<Category> allActiveCategories = categoryService.getAllActiveCategory();
		m.addAttribute("allActiveCategories", allActiveCategories);
	}

	@GetMapping("/admin/addAdmin")
    public String addAdminPage() {
        return "admin/add_admin";  // this loads src/main/resources/templates/admin/add_admin.html
    }
	
	@GetMapping("/admin/index")
	public String index() {
		return "admin/index";
	}

	@GetMapping("/admin/add_products")
	public String add_products(Model m) {
//		m.addAttribute("product", new Product());
		m.addAttribute("categorys", categoryService.getAllCategory());
		return "admin/add_products";
	}

	@GetMapping("/admin/category")
	public String categoryPage(Model m) {
		m.addAttribute("categorys", categoryService.getAllCategory());
		return "admin/category";
	}

	@PostMapping("/admin/saveCategory")
	public String saveCategory(@ModelAttribute Category category, 
	                           @RequestParam("file") MultipartFile file,
	                           RedirectAttributes redirectAttributes) throws IOException {

	    // ✅ Create default image name if none is uploaded
	    String defaultImageName = category.getName().trim().replaceAll("\\s+", "_") + ".png";
	    String imageName = (file != null && !file.isEmpty()) ? file.getOriginalFilename() : defaultImageName;
	    category.setImageName(imageName);

	    boolean existCategory = categoryService.existCategory(category.getName());

	    if (existCategory) {
	        redirectAttributes.addFlashAttribute("addcategoryerrorMsg", "❌ Category name already exists");
	    } else {
	        Category savedCategory = categoryService.saveCategory(category);

	        if (ObjectUtils.isEmpty(savedCategory)) {
	            redirectAttributes.addFlashAttribute("addcategoryerrorMsg", "⚠️ Not saved! Internal server error");
	        } else {

	            // 🔁 Save to both locations if image was uploaded
	            if (file != null && !file.isEmpty()) {
	                try {
	                    // 1️⃣ Runtime folder (Spring Boot serves from here)
	                    File runtimeFolder = new ClassPathResource("static/img").getFile();
	                    Path runtimePath = Paths.get(runtimeFolder.getAbsolutePath() + File.separator + "category_img" + File.separator + file.getOriginalFilename());

	                    // 2️⃣ Source folder (permanent)
	                    Path sourcePath = Paths.get(System.getProperty("user.dir"), "src", "main", "resources", "static", "img", "category_img", file.getOriginalFilename());

	                    // Ensure folders exist
	                    Files.createDirectories(runtimePath.getParent());
	                    Files.createDirectories(sourcePath.getParent());

	                    // Copy to runtime
	                    Files.copy(file.getInputStream(), runtimePath, StandardCopyOption.REPLACE_EXISTING);

	                    // Copy to source (requires a fresh stream)
	                    try (InputStream inputStream = file.getInputStream()) {
	                        Files.copy(inputStream, sourcePath, StandardCopyOption.REPLACE_EXISTING);
	                    }

	                    System.out.println("✅ File saved to:");
	                    System.out.println(" - " + runtimePath);
	                    System.out.println(" - " + sourcePath);

	                } catch (IOException e) {
	                    e.printStackTrace();
	                }

	            } else {
	                // ✏️ If no image uploaded, write default image name to text file
	                String txtFilePath = "C:\\Users\\Public\\Github-uplodes\\Notes\\Spring\\Spring_AOP and Spring MicriServices\\Shopping_Cart____666666\\Catagory.txt";
	                try (BufferedWriter writer = new BufferedWriter(new FileWriter(txtFilePath, true))) {
	                    String imageFileName = category.getName().trim();
	                    writer.write(imageFileName);
	                    writer.newLine();
	                    System.out.println("📝 Default category image name written to file: " + imageFileName);
	                } catch (IOException e) {
	                    e.printStackTrace();
	                }
	            }

	            redirectAttributes.addFlashAttribute("addcategorysuccessMsg", "✅ Category saved successfully");
	        }
	    }
	    return "redirect:/admin/category";
	}


	// ✅ Delete category (and its image from both folders)
	@GetMapping("/admin/deleteCategory/{id}")
	public String deleteCategory(@PathVariable("id") int id, RedirectAttributes redirectAttributes) {
		// Fetch category before deleting it
		Category category = categoryService.getCategoryById(id);
		if (category == null) {
			redirectAttributes.addFlashAttribute("deletecategoryerrorMsg", "❌ Category not found");
			return "redirect:/admin/category";
		}

		String imageName = category.getImageName();

		boolean isDeleted = categoryService.deleteCategory(id);

		if (isDeleted) {
			try {
				// ✅ Path 1: Delete from runtime (target/classes/static/img/category_img)
				File runtimeFile = new ClassPathResource("static/img/category_img/" + imageName).getFile();
				if (runtimeFile.exists()) {
					runtimeFile.delete();
					System.out.println("🗑 Deleted runtime image: " + runtimeFile.getAbsolutePath());
				}

				// ✅ Path 2: Delete from source (src/main/resources/static/img/category_img)
				String sourcePath = System.getProperty("user.dir") + File.separator + "src" + File.separator + "main"
						+ File.separator + "resources" + File.separator + "static" + File.separator + "img"
						+ File.separator + "category_img" + File.separator + imageName;
				File sourceFile = new File(sourcePath);
				if (sourceFile.exists()) {
					sourceFile.delete();
					System.out.println("🗑 Deleted source image: " + sourceFile.getAbsolutePath());
				}

			} catch (IOException e) {
				e.printStackTrace();
				System.out.println("⚠️ Could not delete image files properly.");
			}

			redirectAttributes.addFlashAttribute("deletecategorysuccessMsg", "✅ Category deleted successfully");
		} else {
			redirectAttributes.addFlashAttribute("deletecategoryerrorMsg", "❌ Category not found or could not delete");
		}

		return "redirect:/admin/category";
	}

	@GetMapping("/admin/edit_category/{id}")
	public String edit_category(@PathVariable("id") int id, Model model, RedirectAttributes redirectAttributes) {
		Category category = categoryService.getCategoryById(id);
		if (ObjectUtils.isEmpty(category)) {
			redirectAttributes.addFlashAttribute("editcategoryerrorMsg", "❌ Category not found");
			return "redirect:/admin/category";
		} else {
			model.addAttribute("editcategory", category);
			redirectAttributes.addFlashAttribute("editcategorysuccessMsg", "✅ Category found");
		}
		return "admin/edit_category";
	}

	@PostMapping("/admin/updateCategory")
	public String updateCategory(@ModelAttribute Category category, @RequestParam("file") MultipartFile file,
			RedirectAttributes redirectAttributes) throws IOException {
		Category oldCategory = categoryService.getCategoryById(category.getId());
		String imageName = file.isEmpty() ? oldCategory.getImageName() : file.getOriginalFilename();
		if (!ObjectUtils.isEmpty(oldCategory)) {
			oldCategory.setName(category.getName());
			oldCategory.setActive(category.isActive());
			oldCategory.setImageName(imageName);
		}

		Category updatedCategory = categoryService.saveCategory(oldCategory);
		if (!ObjectUtils.isEmpty(updatedCategory)) {
			if (!file.isEmpty()) {
				if (!file.isEmpty()) {

					// 1️⃣ Runtime folder (served by Spring Boot)
					File saveFile = new ClassPathResource("static/img").getFile();
					Path runtimePath = Paths.get(saveFile.getAbsolutePath() + File.separator + "category_img"
							+ File.separator + file.getOriginalFilename());
					// 2️⃣ Source folder (permanent storage)
					Path sourcePath = Paths
							.get("src/main/resources/static/img/category_img/" + file.getOriginalFilename());
					// Ensure the directories exist
					Files.createDirectories(runtimePath.getParent());
					Files.createDirectories(sourcePath.getParent());
					// Copy to runtime folder
					Files.copy(file.getInputStream(), runtimePath, StandardCopyOption.REPLACE_EXISTING);
					// Copy to source folder (from the runtime file or directly from stream again)
					try (InputStream is = file.getInputStream()) {
						Files.copy(is, sourcePath, StandardCopyOption.REPLACE_EXISTING);
					}
					System.out.println("File saved to:");
					System.out.println(" - " + runtimePath);
					System.out.println(" - " + sourcePath);
				}

			}
			redirectAttributes.addFlashAttribute("updatecategorysuccessMsg", "✅ Category updated successfully");
		} else {
			redirectAttributes.addFlashAttribute("updatecategoryerrorMsg", "❌ Category not updated");
		}

		return "redirect:/admin/category";
	}

	@PostMapping("/admin/saveProduct")
	public String saveProducts(@ModelAttribute Product product, 
	                           @RequestParam("file") MultipartFile image,
	                           RedirectAttributes redirectAttributes) {
	    String defaulNameOfImage = product.getTitle().trim().replaceAll("\\s+", "_") + ".png";
	    String imageName = image.isEmpty() ? defaulNameOfImage : image.getOriginalFilename();

	    System.out.println("IsActive: " + product.getActive());
	    product.setImage(imageName);
	    product.setDiscount(0);
	    product.setDiscountPrice(product.getPrice());
	    Product savedProduct = productService.saveProduct(product);

	    if (!ObjectUtils.isEmpty(savedProduct)) {
	        if (!image.isEmpty()) {
	            // ✅ If image is uploaded, save it like before
	            try {
	                File saveFile = new ClassPathResource("static/img").getFile();
	                Path path = Paths.get(saveFile.getAbsolutePath() + File.separator + "product_img" + File.separator
	                        + image.getOriginalFilename());
	                Path sourcePath = Paths
	                        .get("src/main/resources/static/img/product_img/" + image.getOriginalFilename());

	                Files.createDirectories(path.getParent());
	                Files.createDirectories(sourcePath.getParent());

	                Files.copy(image.getInputStream(), path, StandardCopyOption.REPLACE_EXISTING);

	                try (InputStream is = image.getInputStream()) {
	                    Files.copy(is, sourcePath, StandardCopyOption.REPLACE_EXISTING);
	                }

	                System.out.println("File saved to:");
	                System.out.println(" - " + path);
	                System.out.println(" - " + sourcePath);

	            } catch (IOException e) {
	                e.printStackTrace();
	            }
	        } else {
	            // ✅ If no image is uploaded, write default file name to products.txt
	            String filePath = "C:\\Users\\Public\\Github-uplodes\\Notes\\Spring\\Spring_AOP and Spring MicriServices\\Shopping_Cart____666666\\products.txt";
	            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
	            	String w=defaulNameOfImage.trim().replaceAll("\\s+", "_");
	                writer.write(w);
	                writer.newLine(); // Add a new line after writing
	                System.out.println("Default image name written to file: " + w);
	            } catch (IOException e) {
	                e.printStackTrace();
	            }
	        }

	        redirectAttributes.addFlashAttribute("addproductsuccessMsg", "✅ Product added successfully");
	    } else {
	        redirectAttributes.addFlashAttribute("addproducterrorMsg", "❌ Product not added");
	    }

	    return "redirect:/admin/add_products";
	}


//	@GetMapping("/admin/view_products")
//	public String view_products(Model m) {
//		m.addAttribute("products", productService.getAllProducts());
//		return "admin/products";
//	}

//	@GetMapping("/admin/view_products")
//	public String view_products(Model m, @RequestParam String ch) {
//		List<Product> products = null;
//		if (ch != null && ch.length() > 0) {
//			products = productService.searchProducts(ch);
//		} else {
//			products = productService.getAllProducts();
//		}
//		m.addAttribute("products", products);
//		return "admin/products";
//	}
	@GetMapping("/admin/view_products")
	public String view_products(Model m, @RequestParam(required = false) String ch) {
	    List<Product> products;
	    if (ch != null && !ch.trim().isEmpty()) {
	        products = productService.searchProducts(ch.trim());
	    } else {
	        products = productService.getAllProducts();
	    }
	    m.addAttribute("products", products);
	    return "admin/products";
	}


	@GetMapping("/admin/deleteProduct/{id}")
	public String deleteProduct(@PathVariable int id, RedirectAttributes redirectAttributes) {
		// 1️⃣ Fetch product directly from repository (to get image name before delete)
		Product product = productRepository.findById(id).orElse(null);

		if (product == null) {
			redirectAttributes.addFlashAttribute("deleteproducterrorMsg", "❌ Product not found");
			return "redirect:/admin/view_products";
		}

		String imageName = product.getImage();

		// 2️⃣ Delete product from DB via service
		boolean isDeleted = productService.deleteProductById(id);

		if (isDeleted) {
			// 3️⃣ Delete image file if not default.png
			if (imageName != null && !imageName.equals("default.png")) {
				try {
					// Runtime folder (target/classes/static/img/product_img)
					File runtimeFolder = new ClassPathResource("static/img/product_img").getFile();
					Path runtimeImagePath = Paths.get(runtimeFolder.getAbsolutePath(), imageName);

					// Source folder (src/main/resources/static/img/product_img)
					Path sourceImagePath = Paths.get("src/main/resources/static/img/product_img/", imageName);

					// Delete from both locations
					Files.deleteIfExists(runtimeImagePath);
					Files.deleteIfExists(sourceImagePath);

					System.out.println("Deleted image:");
					System.out.println(" - " + runtimeImagePath);
					System.out.println(" - " + sourceImagePath);

				} catch (IOException e) {
					e.printStackTrace();
				}
			}

			redirectAttributes.addFlashAttribute("deleteproductsuccessMsg", "✅ Product deleted successfully");
		} else {
			redirectAttributes.addFlashAttribute("deleteproducterrorMsg", "❌ Product could not be deleted");
		}

		return "redirect:/admin/view_products";
	}

	@GetMapping("/admin/edit_product/{id}")
	public String edit_product(@PathVariable int id, Model model, RedirectAttributes redirectAttributes) {
		model.addAttribute("editproduct", productService.getProductById(id));
		model.addAttribute("categorys", categoryService.getAllCategory());
		return "admin/edit_products";
	}

	@PostMapping("/admin/updateProduct")
	public String updateProduct(@ModelAttribute Product product, @RequestParam("file") MultipartFile file,
			RedirectAttributes redirectAttributes) {
		Product oldProduct = productService.getProductById(product.getId());
		String imageName = file.isEmpty() ? oldProduct.getImage() : file.getOriginalFilename();
		if (!ObjectUtils.isEmpty(oldProduct)) {
			oldProduct.setTitle(product.getTitle());
			oldProduct.setDescription(product.getDescription());
			oldProduct.setActive(product.getActive());
			oldProduct.setCategory(product.getCategory());
			oldProduct.setImage(imageName);
			oldProduct.setPrice(product.getPrice());
			oldProduct.setStock(product.getStock());
			oldProduct.setDiscount(product.getDiscount());
			// Recalculate discount price
			double discountAmount = (oldProduct.getPrice() * oldProduct.getDiscount()) / 100;
			oldProduct.setDiscountPrice(oldProduct.getPrice() - discountAmount);
		}
		if (product.getDiscount() < 0 || product.getDiscount() > 100) {
			redirectAttributes.addFlashAttribute("updateproducterrorMsg", "❌ Discount must be between 0 and 100");
			return "redirect:/admin/edit_product/" + product.getId();
		} else {
			Product updatedProduct = productService.saveProduct(oldProduct);
			if (!ObjectUtils.isEmpty(updatedProduct)) {
				if (!file.isEmpty()) {
					try {
						// 1️⃣ Runtime folder (served by Spring Boot)
						File saveFile = new ClassPathResource("static/img").getFile();
						Path runtimePath = Paths.get(saveFile.getAbsolutePath() + File.separator + "product_img"
								+ File.separator + file.getOriginalFilename());
						// 2️⃣ Source folder (permanent storage)
						Path sourcePath = Paths
								.get("src/main/resources/static/img/product_img/" + file.getOriginalFilename());
						// Ensure the directories exist
						Files.createDirectories(runtimePath.getParent());
						Files.createDirectories(sourcePath.getParent());
						// Copy to runtime folder
						Files.copy(file.getInputStream(), runtimePath, StandardCopyOption.REPLACE_EXISTING);
						// Copy to source folder (from the runtime file or directly from stream again)
						try (InputStream is = file.getInputStream()) {
							Files.copy(is, sourcePath, StandardCopyOption.REPLACE_EXISTING);
						}
						System.out.println("File saved to:");
						System.out.println(" - " + runtimePath);
						System.out.println(" - " + sourcePath);
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
				redirectAttributes.addFlashAttribute("updateproductsuccessMsg", "✅ Product updated successfully");
			} else {
				redirectAttributes.addFlashAttribute("updateproducterrorMsg", "❌ Product not updated");
			}

			return "redirect:/admin/view_products";
		}
	}

	@GetMapping("/admin/all_users")
	public String all_users(Model m) {
		m.addAttribute("allusers", userService.getAllUsers("ROLE_USER"));
		return "admin/users";
	}

	@GetMapping("/admin/updateUserAccountStatus")
	public String updateUserAccountStatus(@RequestParam Boolean status, @RequestParam Integer id,
			RedirectAttributes redirectAttributes) {
		Boolean f = userService.updateUserAccountStatus(status, id);
		if (f) {
			redirectAttributes.addFlashAttribute("userstatusUPDATEsuccessMsg", "✅ User status updated successfully");
		} else {
			redirectAttributes.addFlashAttribute("userstatusUPDATEerrorMsg", "❌ Could not update user status");
		}
		return "redirect:/admin/all_users";
	}

	@GetMapping("/admin/orders")
	public String getAllOrders(Model m) {
		List<ProductOrder> allOrders = orderService.getAllOrders();
		m.addAttribute("orders", allOrders);
		m.addAttribute("srch", false);
		return "/admin/orders";
	}

	@PostMapping("/admin/update-order-status")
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
		if (!ObjectUtils.isEmpty(updateOrder)) {
			ra.addFlashAttribute("updateOrderSuccessMsg", "Order status updated successfully!");
		} else {
			ra.addFlashAttribute("updateOrderErrorMsg", "Failed to update order status. Please try again.");
		}
		System.out.println("values:" + values);
		return "redirect:/admin/orders";
	}

	@GetMapping("/admin/search")
	public String searchProduct(@RequestParam String orderId, Model m, RedirectAttributes ra) {

		if (orderId != null && orderId.trim().length() > 0) {
			ProductOrder order = orderService.getOrdersByOrderId(orderId.trim());

			if (ObjectUtils.isEmpty(order)) {
				ra.addFlashAttribute("orderNotFoundMsg", "❌ Order ID not found. Please try again.");
				m.addAttribute("orderDtls", null);
			} else {
				m.addAttribute("orderDtls", order);
			}
			m.addAttribute("srch", true);
		} else {
			List<ProductOrder> allOrders = orderService.getAllOrders();
			m.addAttribute("orders", allOrders);
			m.addAttribute("srch", false);
		}
		return "redirect:/admin/orders";
	}
	
	@GetMapping("/admin/overview")
	public String adminOverview(Model model) {
	    model.addAttribute("totalUsers", userRepository.count());
	    model.addAttribute("totalProducts", productRepository.count());
	    model.addAttribute("totalOrders", orderRepository.count());
	    model.addAttribute("totalRevenue", orderRepository.calculateTotalRevenue());
	    model.addAttribute("newUsersThisMonth", userRepository.countUsersRegisteredThisMonth());
	    model.addAttribute("topProductName", productRepository.findTopSellingProductName());

	 // ✅ Order Status (fixed and ordered)
	    List<Object[]> rawStatuses = orderRepository.countOrdersByStatus();

	    // Map of expected statuses in fixed order
	    Map<String, Long> orderStatusCount = new LinkedHashMap<>();
	    orderStatusCount.put("Pending", 0L);
	    orderStatusCount.put("In Progress", 0L);
	    orderStatusCount.put("Out For Delivery", 0L);
	    orderStatusCount.put("Delivered", 0L);
	    orderStatusCount.put("Cancelled", 0L);

	    // Fill actual counts from DB (case-insensitive match)
	    for (Object[] row : rawStatuses) {
	        String status = ((String) row[0]).trim().toUpperCase();
	        Long count = ((Number) row[1]).longValue();

	        if (status.contains("PENDING")) orderStatusCount.put("Pending", count);
	        else if (status.contains("IN PROGRESS")) orderStatusCount.put("In Progress", count);
	        else if (status.contains("OUT FOR DELIVERY")) orderStatusCount.put("Out For Delivery", count);
	        else if (status.contains("DELIVERED")) orderStatusCount.put("Delivered", count);
	        else if (status.contains("CANCELLED")) orderStatusCount.put("Cancelled", count);
	    }

	    model.addAttribute("orderStatusLabels", new ArrayList<>(orderStatusCount.keySet()));
	    model.addAttribute("orderStatusCount", new ArrayList<>(orderStatusCount.values()));


	    // Category Sales
	    List<Object[]> categorySales = orderRepository.categoryWiseSales();
	    model.addAttribute("categoryNames", categorySales.stream().map(o -> o[0]).toList());
	    model.addAttribute("categorySales", categorySales.stream().map(o -> o[1]).toList());

	    // Monthly Revenue
	    List<Object[]> monthlyRevenue = orderRepository.getMonthlyRevenueTrend();
	    model.addAttribute("months", monthlyRevenue.stream().map(o -> o[0]).toList());
	    model.addAttribute("monthlyRevenue", monthlyRevenue.stream().map(o -> o[1]).toList());

	    // Monthly User Registrations
	    List<Object[]> monthlyUsers = userRepository.getMonthlyUserRegistrations();
	    model.addAttribute("months", monthlyUsers.stream().map(o -> o[0]).toList());
	    model.addAttribute("monthlyUsers", monthlyUsers.stream().map(o -> ((Number)o[1]).intValue()).toList());
	 // 🏆 Top 5 Selling Products
	    List<Object[]> topProducts = orderRepository.findTopSellingProducts();
	    model.addAttribute("topProducts", topProducts);
	    
	 // 🕒 Recent Orders
	    List<Object[]> recentOrders = orderRepository.findRecentOrders();

	    // ✅ Safely format LocalDate into "dd MMM yyyy"
	    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy");
	    List<Object[]> formattedOrders = recentOrders.stream().map(o -> {
	        String orderId = String.valueOf(o[0]);
	        String formattedDate = "";
	        try {
	            if (o[1] instanceof LocalDate date) {
	                formattedDate = date.format(formatter);
	            } else {
	                formattedDate = String.valueOf(o[1]);
	            }
	        } catch (Exception e) {
	            formattedDate = String.valueOf(o[1]);
	        }
	        String status = String.valueOf(o[2]);
	        Double total = o[3] != null ? Double.valueOf(o[3].toString()) : 0.0;
	        return new Object[]{orderId, formattedDate, status, total};
	    }).toList();

	    model.addAttribute("recentOrders", formattedOrders);

        return "admin/overview";
	}


}