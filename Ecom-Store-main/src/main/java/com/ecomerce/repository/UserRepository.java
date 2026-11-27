package com.ecomerce.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ecomerce.model.UserDtls;

public interface UserRepository extends JpaRepository<UserDtls, Integer> {

	public UserDtls findByEmail(String email);

	public List<UserDtls> findByRole(String role);
	
	public UserDtls findByToken(String token);
	@Query("SELECT COUNT(u) FROM UserDtls u WHERE MONTH(u.lockTime) = MONTH(CURRENT_DATE()) AND YEAR(u.lockTime) = YEAR(CURRENT_DATE())")
	int countUsersRegisteredThisMonth();

	@Query(value = """
		    WITH months AS (
		        SELECT DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL n MONTH), '%b') AS month_label,
		               DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL n MONTH), '%Y-%m') AS month_key
		        FROM (SELECT 0 AS n UNION ALL SELECT 1 UNION ALL SELECT 2 UNION ALL SELECT 3 UNION ALL SELECT 4 UNION ALL SELECT 5) AS last6
		    )
		    SELECT m.month_label, IFNULL(COUNT(u.id), 0) AS total_users
		    FROM months m
		    LEFT JOIN user_dtls u 
		        ON DATE_FORMAT(u.created_at, '%Y-%m') = m.month_key
		    GROUP BY m.month_label, m.month_key
		    ORDER BY STR_TO_DATE(m.month_key, '%Y-%m');
		    """, nativeQuery = true)
		List<Object[]> getMonthlyUserRegistrations();



}
