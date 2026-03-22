package com.gopinath.poc.repository;

import com.gopinath.poc.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA repository — gives us full CRUD for free.
 *
 * JpaRepository<Payment, String> provides:
 *   findAll()        → SELECT * FROM payments
 *   findById(id)     → SELECT * FROM payments WHERE id = ?
 *   save(payment)    → INSERT or UPDATE
 *   deleteById(id)   → DELETE FROM payments WHERE id = ?
 */
@Repository
public interface PaymentRepository extends JpaRepository<Payment, String> {

    // Derived query — Spring generates the SQL from the method name
    List<Payment> findByStatus(String status);

    // Custom JPQL query for search
    @Query("""
        SELECT p FROM Payment p
        WHERE LOWER(p.from) LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(p.to)   LIKE LOWER(CONCAT('%', :term, '%'))
           OR LOWER(p.id)   LIKE LOWER(CONCAT('%', :term, '%'))
        """)
    List<Payment> search(@Param("term") String term);

    List<Payment> findAllByOrderByDateDesc();
}
