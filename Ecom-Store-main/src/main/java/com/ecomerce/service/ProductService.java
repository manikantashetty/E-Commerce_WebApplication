package com.ecomerce.service;

import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;

import com.ecomerce.model.Product;

public interface ProductService {

	public Product saveProduct(Product product);
	public List<Product> getAllProducts();
	public boolean deleteProductById(int id);
	public Product getProductById(int id);
	public Product updateProduct(Product product);
	public List<Product> getAllActiveProducts();
//	public List<Product> searchProducts(String ch);
	 Page<Product> searchProductsPagination(String keyword, int pageNo, int pageSize);
	 public Page<Product> getAllActiveProductsPagination(int pageNo, int pageSize);
	 Map<String, Page<Product>> getProductsByCategoryWithPagination(int pageNo, int pageSize);
//	 Map<String, Page<Product>> getProductsByCategoryWithPagination(Map<String, Integer> categoryPageMap, int pageSize);
	 
	 Map<Integer, Object> getProductsByCategoryPagination(Map<Integer, Integer> categoryPageMap, int pageSize);
	 public List<Product> searchProducts(String trim);
	 public Map<String, List<Product>> getTopProductsByCategory();

}
