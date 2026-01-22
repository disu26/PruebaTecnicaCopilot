package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.exception.ProductNotFoundException;
import com.ecommerce.backend.model.Product;
import com.ecommerce.backend.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class ProductService {

    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    /**
     * Obtiene todos los productos
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getAllProducts() {
        return productRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene un producto por ID
     */
    @Transactional(readOnly = true)
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
        return convertToDTO(product);
    }

    /**
     * Crea un nuevo producto
     */
    public ProductDTO createProduct(ProductDTO productDTO) {
        // Validar que no exista un producto con el mismo nombre
        if (productRepository.existsByNombreIgnoreCase(productDTO.getNombre())) {
            throw new IllegalArgumentException("Ya existe un producto con el nombre: " + productDTO.getNombre());
        }

        Product product = convertToEntity(productDTO);
        Product savedProduct = productRepository.save(product);
        return convertToDTO(savedProduct);
    }

    /**
     * Actualiza un producto existente
     */
    public ProductDTO updateProduct(Long id, ProductDTO productDTO) {
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        // Validar que no exista otro producto con el mismo nombre
        if (!existingProduct.getNombre().equalsIgnoreCase(productDTO.getNombre()) &&
                productRepository.existsByNombreIgnoreCase(productDTO.getNombre())) {
            throw new IllegalArgumentException("Ya existe un producto con el nombre: " + productDTO.getNombre());
        }

        // Actualizar campos
        existingProduct.setNombre(productDTO.getNombre());
        existingProduct.setDescripcion(productDTO.getDescripcion());
        existingProduct.setPrecio(productDTO.getPrecio());
        existingProduct.setStock(productDTO.getStock());

        Product updatedProduct = productRepository.save(existingProduct);
        return convertToDTO(updatedProduct);
    }

    /**
     * Elimina un producto por ID
     */
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new ProductNotFoundException(id);
        }
        productRepository.deleteById(id);
    }

    /**
     * Busca productos por nombre
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> searchProductsByName(String nombre) {
        return productRepository.findByNombreContainingIgnoreCase(nombre)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene productos con stock disponible
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsWithStock() {
        return productRepository.findByStockGreaterThan(0)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene productos con stock bajo
     */
    @Transactional(readOnly = true)
    public List<ProductDTO> getProductsWithLowStock(Integer umbral) {
        return productRepository.findProductsWithLowStock(umbral)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Actualiza el stock de un producto
     */
    public ProductDTO updateStock(Long id, Integer cantidad) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        int nuevoStock = product.getStock() + cantidad;
        if (nuevoStock < 0) {
            throw new IllegalArgumentException("Stock insuficiente. Stock actual: " + product.getStock());
        }

        product.setStock(nuevoStock);
        Product updatedProduct = productRepository.save(product);
        return convertToDTO(updatedProduct);
    }

    // Métodos de conversión

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        dto.setId(product.getId());
        dto.setNombre(product.getNombre());
        dto.setDescripcion(product.getDescripcion());
        dto.setPrecio(product.getPrecio());
        dto.setStock(product.getStock());
        dto.setFechaCreacion(product.getFechaCreacion());
        dto.setFechaActualizacion(product.getFechaActualizacion());
        return dto;
    }

    private Product convertToEntity(ProductDTO dto) {
        Product product = new Product();
        product.setId(dto.getId());
        product.setNombre(dto.getNombre());
        product.setDescripcion(dto.getDescripcion());
        product.setPrecio(dto.getPrecio());
        product.setStock(dto.getStock());
        return product;
    }
}
