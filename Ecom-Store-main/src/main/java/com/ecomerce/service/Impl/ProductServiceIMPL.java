package com.ecomerce.service.Impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.util.ObjectUtils;

import com.ecomerce.model.Category;
import com.ecomerce.model.Product;
import com.ecomerce.repository.ProductOrderRepository;
import com.ecomerce.repository.ProductRepository;
import com.ecomerce.service.CategoryService;
import com.ecomerce.service.ProductService;

@Service
public class ProductServiceIMPL implements ProductService {

	@Autowired
	public ProductRepository productRepository;
	@Autowired
	public CategoryService categoryService;
	@Autowired
	private ProductOrderRepository productOrderRepository;
	
	@Override
	public Product saveProduct(Product product) {
		return productRepository.save(product);
	}

	@Override
	public List<Product> getAllProducts() {
		return productRepository.findAll();
	}

	@Override
	public boolean deleteProductById(int id) {
		Product product = productRepository.findById(id).orElse(null);
		if (!ObjectUtils.isEmpty(product)) {
			productRepository.deleteById(id);
			return true;
		}
		return false;
	}

	@Override
	public Product getProductById(int id) {
		Product product = productRepository.findById(id).orElse(null);
		return product;
	}

	@Override
	public Product updateProduct(Product product) {
		Product existingProduct = productRepository.findById(product.getId()).orElse(null);
		return null;
	}

	@Override
	public List<Product> getAllActiveProducts() {
		List<Product> products = productRepository.findByActiveTrue();
		return products;
	}

//	@Override
//	public List<Product> getAllActiveProducts(String category) {
//		List<Product> products = null;
//		if (ObjectUtils.isEmpty(category)) {
//			products = productRepository.findByActiveTrue();
//		} else {
//			products = productRepository.findByCategory(category);
//		}
//		return products;
//	}

	@Override
	public List<Product> searchProducts(String ch) {
		return (List<Product>) productRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(ch, ch, null);
	}
	


	 @Override
	    public Page<Product> getAllActiveProductsPagination(int pageNo, int pageSize) {
	        Pageable pageable = PageRequest.of(pageNo, pageSize);
	        return productRepository.findByActiveTrue(pageable);
	    }
	 
	 @Override
	 public Page<Product> searchProductsPagination(String keyword, int pageNo, int pageSize) {
	     Pageable pageable = PageRequest.of(pageNo, pageSize);
	     return productRepository.findByTitleContainingIgnoreCaseOrCategoryContainingIgnoreCase(keyword, keyword, pageable);
	 }
	 @Override
	 public Map<String, Page<Product>> getProductsByCategoryWithPagination(int pageNo, int pageSize) {
	     Map<String, Page<Product>> pagedProductsByCategory = new LinkedHashMap<>();
	     List<Category> categories = categoryService.getAllActiveCategory();  // Inject categoryService

	     for (Category category : categories) {
	         Pageable pageable = PageRequest.of(pageNo, pageSize);
	         Page<Product> pagedProducts = productRepository.findByCategoryAndActiveTrue(category.getName(), pageable);
	         pagedProductsByCategory.put(category.getName(), pagedProducts);
	     }
	     return pagedProductsByCategory;
	 }
//	 @Override
//	 public Map<String, Page<Product>> getProductsByCategoryWithPagination(Map<String, Integer> categoryPageMap, int pageSize) {
//	     Map<String, Page<Product>> categoryPageProducts = new LinkedHashMap<>();
//	     List<Category> categories = categoryService.getAllActiveCategory();
//
//	     for (Category category : categories) {
//	         int pageNo = categoryPageMap.getOrDefault(category.getName(), 0);
//	         Pageable pageable = PageRequest.of(pageNo, pageSize);
//	         Page<Product> pagedProducts = productRepository.findByCategoryAndActiveTrue(category.getName(), pageable);
//	         categoryPageProducts.put(category.getName(), pagedProducts);
//	     }
//
//	     return categoryPageProducts;
//	 }
	 @Override
	    public Map<Integer, Object> getProductsByCategoryPagination(Map<Integer, Integer> categoryPageMap, int pageSize) {
	        Map<Integer, Object> categoryPageProducts = new LinkedHashMap<>();
	        List<Category> categories = categoryService.getAllActiveCategory();

	        for (Category category : categories) {
	            int pageNo = categoryPageMap.getOrDefault(category.getId(), 0);
	            Pageable pageable = PageRequest.of(pageNo, pageSize);
	            Page<Product> pagedProducts = productRepository.findByCategoryAndActiveTrue(category.getName(), pageable);
	            categoryPageProducts.put(category.getId(), pagedProducts);
	        }

	        return categoryPageProducts;
	    }
	 
	// ProductServiceIMPL.java

	 @Override
	 public Map<String, List<Product>> getTopProductsByCategory() {
	     List<Object[]> results = productOrderRepository.findTopOrderedProducts();
	     Map<String, List<Product>> topProductsByCategory = new LinkedHashMap<>();

	     for (Object[] row : results) {
	         String category = (String) row[0];
	         Product product = (Product) row[1];

	         topProductsByCategory
	             .computeIfAbsent(category, k -> new ArrayList<>())
	             .add(product);
	     }

	     // Limit each category to top 2 products
	     topProductsByCategory.replaceAll((key, value) ->
	         value.size() > 2 ? value.subList(0, 2) : value
	     );

	     return topProductsByCategory;
	 }



}
