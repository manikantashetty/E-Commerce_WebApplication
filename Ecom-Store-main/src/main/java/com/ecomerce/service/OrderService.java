package com.ecomerce.service;

import java.util.List;

import com.ecomerce.model.OrderRequest;
import com.ecomerce.model.ProductOrder;

public interface OrderService {

	public void saveOrder(Integer userid, OrderRequest orderRequest) throws Exception;
	public List<ProductOrder> getOrdersByUser(Integer userid); 
	public ProductOrder updateOrderStatus(Integer id, String status);
	public List<ProductOrder> getAllOrders();
	public ProductOrder getOrdersByOrderId(String orderId);

}
