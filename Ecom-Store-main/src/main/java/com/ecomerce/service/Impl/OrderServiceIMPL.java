//package com.ecomerce.service.Impl;
//
//import java.time.LocalDate;
//import java.util.List;
//import java.util.Optional;
//import java.util.UUID;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.stereotype.Service;
//
//import com.ecomerce.model.Cart;
//import com.ecomerce.model.OrderAddress;
//import com.ecomerce.model.OrderRequest;
//import com.ecomerce.model.Product;
//import com.ecomerce.model.ProductOrder;
//import com.ecomerce.repository.CartRepository;
//import com.ecomerce.repository.ProductOrderRepository;
//import com.ecomerce.repository.ProductRepository;
//import com.ecomerce.service.OrderService;
//import com.ecomerce.util.CommonUtils;
//import com.ecomerce.util.OrderStatus;
//
//@Service
//public class OrderServiceIMPL implements OrderService {
//	@Autowired
//	private ProductOrderRepository orderRepository;
//
//	@Autowired
//	private CartRepository cartRepository;
//
//	@Autowired
//	private CommonUtils commonUtils;
//	@Autowired
//	private ProductRepository productRepository;
//
////	@Override
////	public void saveOrder(Integer userid, OrderRequest orderRequest) throws Exception {
////
////		List<Cart> carts = cartRepository.findByUserId(userid);
////
////		for (Cart cart : carts) {
////
////			ProductOrder order = new ProductOrder();
////
////			order.setOrderId(UUID.randomUUID().toString());
////			order.setOrderDate(LocalDate.now());
////
////			order.setProduct(cart.getProduct());
////			order.setPrice(cart.getProduct().getDiscountPrice());
////
////			order.setQuantity(cart.getQuantity());
////			order.setUser(cart.getUser());
////
////			order.setStatus(OrderStatus.IN_PROGRESS.getName());
////			order.setPaymentType(orderRequest.getPaymentType());
////
////			OrderAddress address = new OrderAddress();
////			address.setFirstName(orderRequest.getFirstName());
////			address.setLastName(orderRequest.getLastName());
////			address.setEmail(orderRequest.getEmail());
////			address.setMobileNo(orderRequest.getMobileNo());
////			address.setAddress(orderRequest.getAddress());
////			address.setCity(orderRequest.getCity());
////			address.setState(orderRequest.getState());
////			address.setPincode(orderRequest.getPincode());
////
////			order.setOrderAddress(address);
////			ProductOrder saveOrder = orderRepository.save(order);
////			// ✅ Decrease product stock by ordered quantity
////			Product product = cart.getProduct();
////			int updatedStock = product.getStock() - cart.getQuantity();
////			product.setStock(updatedStock);
////			productRepository.save(product);
////
////			commonUtils.sendMailForProductOrder(saveOrder, "SUCCESS");
////		}
////	}
////
//	@Override
//	public List<ProductOrder> getOrdersByUser(Integer userId) {
//		List<ProductOrder> orders = orderRepository.findByUserId(userId);
//		return orders;
//
//	}
//	
//	@Override
//	public void saveOrder(Integer userid, OrderRequest orderRequest) throws Exception {
//
//	    List<Cart> carts = cartRepository.findByUserId(userid);
//
//	    for (Cart cart : carts) {
//
//	        ProductOrder order = new ProductOrder();
//	        order.setOrderId(UUID.randomUUID().toString());
//	        order.setOrderDate(LocalDate.now());
//	        order.setProduct(cart.getProduct());
//	        order.setPrice(cart.getProduct().getDiscountPrice());
//	        order.setQuantity(cart.getQuantity());
//	        order.setUser(cart.getUser());
//	        order.setStatus(OrderStatus.IN_PROGRESS.getName());
//	        order.setPaymentType(orderRequest.getPaymentType());
//
//	        // ✅ Set Payment Status
//	        if ("ONLINE".equalsIgnoreCase(orderRequest.getPaymentType())) {
//	            commonUtils.sendPdfInvoice(order, false);
//	        }
//	        else {
//	            order.setPaymentStatus("NOT_PAID");
//	            order.setPaymentMode("COD");
//	        }
//
//
//	        // ✅ Set Address
//	        OrderAddress address = new OrderAddress();
//	        address.setFirstName(orderRequest.getFirstName());
//	        address.setLastName(orderRequest.getLastName());
//	        address.setEmail(orderRequest.getEmail());
//	        address.setMobileNo(orderRequest.getMobileNo());
//	        address.setAddress(orderRequest.getAddress());
//	        address.setCity(orderRequest.getCity());
//	        address.setState(orderRequest.getState());
//	        address.setPincode(orderRequest.getPincode());
//	        order.setOrderAddress(address);
//
//	        ProductOrder saveOrder = orderRepository.save(order);
//
//	        // ✅ Decrease stock
//	        Product product = cart.getProduct();
//	        product.setStock(product.getStock() - cart.getQuantity());
//	        productRepository.save(product);
//
//	        // ✅ Send Order Confirmation Mail
//	        commonUtils.sendMailForProductOrder(saveOrder, "SUCCESS");
//
//	        // ✅ Send Invoice for ONLINE Payment
//	        if ("ONLINE".equalsIgnoreCase(orderRequest.getPaymentType())) {
//	            commonUtils.sendInvoiceMail(saveOrder, true);
//	        }
//	    }
//	}
//
//
////	@Override
////	public ProductOrder updateOrderStatus(Integer id, String status) {
////		Optional<ProductOrder> findById = orderRepository.findById(id);
////		if (findById.isPresent()) {
////			ProductOrder productOrder = findById.get();
////			productOrder.setStatus(status);
////			ProductOrder updateOrder = orderRepository.save(productOrder);
////			return updateOrder;
////		}
////		if (status.equalsIgnoreCase(OrderStatus.CANCEL.getName())) {
////		    Product product = findById.get().getProduct();
////		    int restoredStock = product.getStock() + findById.get().getQuantity();
////		    product.setStock(restoredStock);
////		    productRepository.save(product);
////		}
////		return null;
////	}
////	@Override
////	public ProductOrder updateOrderStatus(Integer id, String status) {
////	    Optional<ProductOrder> findById = orderRepository.findById(id);
////	    if (findById.isPresent()) {
////	        ProductOrder productOrder = findById.get();
////	        productOrder.setStatus(status);
////
////	        // ✅ Handle stock rollback if order is cancelled
////	        if (status.equalsIgnoreCase(OrderStatus.CANCEL.getName())) {
////	            Product product = productOrder.getProduct();
////	            int restoredStock = product.getStock() + productOrder.getQuantity();
////	            product.setStock(restoredStock);
////	            productRepository.save(product);
////	        }
////
////	        return orderRepository.save(productOrder);
////	    }
////	    return null;
////	}
//	
//	@Override
//	public ProductOrder updateOrderStatus(Integer id, String status) {
//	    Optional<ProductOrder> findById = orderRepository.findById(id);
//	    if (findById.isPresent()) {
//	        ProductOrder productOrder = findById.get();
//	        productOrder.setStatus(status);
//
//	        // ✅ Refund logic
//	        if (status.equalsIgnoreCase(OrderStatus.CANCEL.getName())) {
//	            Product product = productOrder.getProduct();
//	            int restoredStock = product.getStock() + productOrder.getQuantity();
//	            product.setStock(restoredStock);
//	            productRepository.save(product);
//
//	            // ✅ If payment was online, mark refunded and send refund mail
//	            if ("PAID".equalsIgnoreCase(productOrder.getPaymentStatus())) {
//	                productOrder.setPaymentStatus("REFUNDED");
//	                commonUtils.sendPdfInvoice(productOrder, true);
//	            }
//
//	        }
//
//	        return orderRepository.save(productOrder);
//	    }
//	    return null;
//	}
//
//
//
//	@Override
//	public List<ProductOrder> getAllOrders() {
//		return orderRepository.findAll();
//
//	}
//
//	@Override
//	public ProductOrder getOrdersByOrderId(String orderId) {
//		return orderRepository.findByOrderId(orderId);
//	}
//
//
//	
//}



















package com.ecomerce.service.Impl;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ecomerce.model.Cart;
import com.ecomerce.model.OrderAddress;
import com.ecomerce.model.OrderRequest;
import com.ecomerce.model.Product;
import com.ecomerce.model.ProductOrder;
import com.ecomerce.repository.CartRepository;
import com.ecomerce.repository.ProductOrderRepository;
import com.ecomerce.repository.ProductRepository;
import com.ecomerce.service.OrderService;
import com.ecomerce.util.CommonUtils;
import com.ecomerce.util.OrderStatus;

@Service
public class OrderServiceIMPL implements OrderService {

    @Autowired
    private ProductOrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CommonUtils commonUtils;

    @Autowired
    private ProductRepository productRepository;

    @Override
    public void saveOrder(Integer userid, OrderRequest orderRequest) throws Exception {

        List<Cart> carts = cartRepository.findByUserId(userid);

        for (Cart cart : carts) {

            ProductOrder order = new ProductOrder();
            order.setOrderId(UUID.randomUUID().toString());
            order.setOrderDate(LocalDate.now());
            order.setProduct(cart.getProduct());
            order.setPrice(cart.getProduct().getDiscountPrice());
            order.setQuantity(cart.getQuantity());
            order.setUser(cart.getUser());
            order.setStatus(OrderStatus.IN_PROGRESS.getName());
            order.setPaymentType(orderRequest.getPaymentType());

            // ✅ Set payment status and mode
            if ("ONLINE".equalsIgnoreCase(orderRequest.getPaymentType())) {
                order.setPaymentStatus("PAID");
                order.setPaymentMode(orderRequest.getPaymentMode() != null ? orderRequest.getPaymentMode() : "Online Payment");
            } else {
                order.setPaymentStatus("NOT_PAID");
                order.setPaymentMode("COD");
            }

            // ✅ Set address
            OrderAddress address = new OrderAddress();
            address.setFirstName(orderRequest.getFirstName());
            address.setLastName(orderRequest.getLastName());
            address.setEmail(orderRequest.getEmail());
            address.setMobileNo(orderRequest.getMobileNo());
            address.setAddress(orderRequest.getAddress());
            address.setCity(orderRequest.getCity());
            address.setState(orderRequest.getState());
            address.setPincode(orderRequest.getPincode());
            order.setOrderAddress(address);

            ProductOrder savedOrder = orderRepository.save(order);

            // ✅ Update stock
            Product product = cart.getProduct();
            product.setStock(product.getStock() - cart.getQuantity());
            productRepository.save(product);

            // ✅ Send confirmation mail
            commonUtils.sendMailForProductOrder(savedOrder, "SUCCESS");

            // ✅ Send invoice only for online payments
            if ("ONLINE".equalsIgnoreCase(savedOrder.getPaymentType())) {
                ProductOrder reloaded = orderRepository.findById(savedOrder.getId()).orElse(savedOrder);
                commonUtils.sendPdfInvoice(reloaded, false);
            }
        }
    }

    @Override
    public List<ProductOrder> getOrdersByUser(Integer userId) {
        return orderRepository.findByUserId(userId);
    }

    @Override
    public ProductOrder updateOrderStatus(Integer id, String status) {
        Optional<ProductOrder> optOrder = orderRepository.findById(id);
        if (optOrder.isPresent()) {
            ProductOrder productOrder = optOrder.get();
            productOrder.setStatus(status);

            // ✅ Handle cancel and refund
            if (status.equalsIgnoreCase(OrderStatus.CANCEL.getName())) {
                Product product = productOrder.getProduct();
                product.setStock(product.getStock() + productOrder.getQuantity());
                productRepository.save(product);

                if ("PAID".equalsIgnoreCase(productOrder.getPaymentStatus())) {
                    productOrder.setPaymentStatus("REFUNDED");

                    // 🔁 Re-fetch before sending refund invoice
                    ProductOrder reloaded = orderRepository.findById(id).orElse(productOrder);
                    commonUtils.sendPdfInvoice(reloaded, true);
                }
            }

            return orderRepository.save(productOrder);
        }
        return null;
    }

    @Override
    public List<ProductOrder> getAllOrders() {
        return orderRepository.findAll();
    }

    @Override
    public ProductOrder getOrdersByOrderId(String orderId) {
        return orderRepository.findByOrderId(orderId);
    }
}
