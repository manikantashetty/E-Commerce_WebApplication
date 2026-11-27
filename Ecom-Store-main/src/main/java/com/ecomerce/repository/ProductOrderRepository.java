package com.ecomerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ecomerce.model.ProductOrder;

public interface ProductOrderRepository extends JpaRepository<ProductOrder, Integer>{

	List<ProductOrder> findByUserId(Integer userId);

	ProductOrder findByOrderId(String orderId);
	
	@Query("""
	        SELECT p.category, p, COUNT(p.id) AS total
	        FROM ProductOrder po
	        JOIN po.product p
	        WHERE po.status = 'Delivered'
	        GROUP BY p.id, p.category
	        ORDER BY total DESC
	    """)
	    List<Object[]> findTopOrderedProducts();

	    @Query("SELECT SUM(o.price * o.quantity) FROM ProductOrder o WHERE o.status = 'Delivered'")
	    Double calculateTotalRevenue();

	    @Query("""
	    	    SELECT TRIM(UPPER(o.status)) AS status, COUNT(o)
	    	    FROM ProductOrder o
	    	    GROUP BY TRIM(UPPER(o.status))
	    	    ORDER BY status
	    	    """)
	    	List<Object[]> countOrdersByStatus();



	    	@Query("""
	    		    SELECT LOWER(TRIM(p.category)) AS category, SUM(o.quantity) AS total_quantity
	    		    FROM ProductOrder o
	    		    JOIN o.product p
	    		    WHERE o.status = 'Delivered'
	    		    GROUP BY LOWER(TRIM(p.category))
	    		    ORDER BY total_quantity DESC
	    		    """)
	    		List<Object[]> categoryWiseSales();





	    	 // ✅ Monthly Revenue Trend (6 months)
	        @Query(value = """
	            SELECT DATE_FORMAT(MIN(o.order_date), '%b') AS month,
	                   SUM(o.price * o.quantity) AS total
	            FROM product_order o
	            WHERE o.status = 'Delivered'
	              AND o.order_date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH)
	            GROUP BY YEAR(o.order_date), MONTH(o.order_date)
	            ORDER BY YEAR(o.order_date), MONTH(o.order_date)
	            """, nativeQuery = true)
	        List<Object[]> getMonthlyRevenueTrend();


	     // 🕒 Recent 5 Orders
	        @Query("""
	        	    SELECT o.orderId, o.orderDate, o.status, (o.price * o.quantity) AS total
	        	    FROM ProductOrder o
	        	    ORDER BY o.orderDate DESC, o.id DESC
	        	""")
	        	List<Object[]> findRecentOrders();




	     // 🏆 Top Selling Products
	        	@Query("""
	        		    SELECT p.title, SUM(o.quantity) AS qty, p.image
	        		    FROM ProductOrder o
	        		    JOIN o.product p
	        		    WHERE o.status = 'Delivered'
	        		    GROUP BY p.id, p.title, p.image
	        		    ORDER BY qty DESC
	        		    LIMIT 5
	        		""")
	        		List<Object[]> findTopSellingProducts();


	    
}
