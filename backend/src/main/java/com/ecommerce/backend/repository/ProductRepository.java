package com.ecommerce.backend.repository;

import com.ecommerce.backend.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Busca productos por nombre (búsqueda parcial, case-insensitive)
     */
    List<Product> findByNombreContainingIgnoreCase(String nombre);

    /**
     * Busca productos con stock disponible
     */
    List<Product> findByStockGreaterThan(Integer stock);

    /**
     * Busca productos con stock bajo (menor o igual a un umbral)
     */
    @Query("SELECT p FROM Product p WHERE p.stock <= :umbral")
    List<Product> findProductsWithLowStock(Integer umbral);

    /**
     * Verifica si existe un producto con el nombre especificado
     */
    boolean existsByNombreIgnoreCase(String nombre);

    /**
     * Busca un producto por nombre exacto
     */
    Optional<Product> findByNombreIgnoreCase(String nombre);
}
