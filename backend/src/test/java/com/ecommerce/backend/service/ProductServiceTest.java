package com.ecommerce.backend.service;

import com.ecommerce.backend.dto.ProductDTO;
import com.ecommerce.backend.exception.ProductNotFoundException;
import com.ecommerce.backend.model.Product;
import com.ecommerce.backend.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    private Product product;
    private ProductDTO productDTO;

    @BeforeEach
    void setUp() {
        product = new Product();
        product.setId(1L);
        product.setNombre("Laptop HP");
        product.setDescripcion("Laptop HP 15.6 pulgadas");
        product.setPrecio(new BigDecimal("799.99"));
        product.setStock(25);
        product.setFechaCreacion(LocalDateTime.now());
        product.setFechaActualizacion(LocalDateTime.now());

        productDTO = new ProductDTO();
        productDTO.setId(1L);
        productDTO.setNombre("Laptop HP");
        productDTO.setDescripcion("Laptop HP 15.6 pulgadas");
        productDTO.setPrecio(new BigDecimal("799.99"));
        productDTO.setStock(25);
    }

    @Test
    void getAllProductsReturnsAllProducts() {
        Product product2 = new Product();
        product2.setId(2L);
        product2.setNombre("Mouse");
        product2.setDescripcion("Mouse inalámbrico");
        product2.setPrecio(new BigDecimal("29.99"));
        product2.setStock(50);

        when(productRepository.findAll()).thenReturn(Arrays.asList(product, product2));

        List<ProductDTO> result = productService.getAllProducts();

        assertEquals(2, result.size());
        assertEquals("Laptop HP", result.get(0).getNombre());
        assertEquals("Mouse", result.get(1).getNombre());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void getAllProductsReturnsEmptyListWhenNoProducts() {
        when(productRepository.findAll()).thenReturn(Collections.emptyList());

        List<ProductDTO> result = productService.getAllProducts();

        assertTrue(result.isEmpty());
        verify(productRepository, times(1)).findAll();
    }

    @Test
    void getProductByIdReturnsProductWhenExists() {
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        ProductDTO result = productService.getProductById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Laptop HP", result.getNombre());
        assertEquals(new BigDecimal("799.99"), result.getPrecio());
        verify(productRepository, times(1)).findById(1L);
    }

    @Test
    void getProductByIdThrowsExceptionWhenNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.getProductById(999L));
        verify(productRepository, times(1)).findById(999L);
    }

    @Test
    void createProductSuccessfullyCreatesNewProduct() {
        when(productRepository.existsByNombreIgnoreCase(anyString())).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(product);

        ProductDTO result = productService.createProduct(productDTO);

        assertNotNull(result);
        assertEquals("Laptop HP", result.getNombre());
        assertEquals(new BigDecimal("799.99"), result.getPrecio());
        verify(productRepository, times(1)).existsByNombreIgnoreCase("Laptop HP");
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void createProductThrowsExceptionWhenNameAlreadyExists() {
        when(productRepository.existsByNombreIgnoreCase("Laptop HP")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.createProduct(productDTO)
        );

        assertTrue(exception.getMessage().contains("Ya existe un producto con el nombre"));
        verify(productRepository, times(1)).existsByNombreIgnoreCase("Laptop HP");
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProductSuccessfullyUpdatesExistingProduct() {
        ProductDTO updatedDTO = new ProductDTO();
        updatedDTO.setNombre("Laptop HP Gaming");
        updatedDTO.setDescripcion("Laptop HP Gaming con RTX");
        updatedDTO.setPrecio(new BigDecimal("1299.99"));
        updatedDTO.setStock(15);

        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setNombre("Laptop HP Gaming");
        updatedProduct.setDescripcion("Laptop HP Gaming con RTX");
        updatedProduct.setPrecio(new BigDecimal("1299.99"));
        updatedProduct.setStock(15);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.existsByNombreIgnoreCase("Laptop HP Gaming")).thenReturn(false);
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductDTO result = productService.updateProduct(1L, updatedDTO);

        assertNotNull(result);
        assertEquals("Laptop HP Gaming", result.getNombre());
        assertEquals(new BigDecimal("1299.99"), result.getPrecio());
        assertEquals(15, result.getStock());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateProductThrowsExceptionWhenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.updateProduct(999L, productDTO));
        verify(productRepository, times(1)).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProductThrowsExceptionWhenNewNameAlreadyExists() {
        ProductDTO updatedDTO = new ProductDTO();
        updatedDTO.setNombre("Mouse Gaming");
        updatedDTO.setDescripcion("Mouse RGB");
        updatedDTO.setPrecio(new BigDecimal("89.99"));
        updatedDTO.setStock(20);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.existsByNombreIgnoreCase("Mouse Gaming")).thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateProduct(1L, updatedDTO)
        );

        assertTrue(exception.getMessage().contains("Ya existe un producto con el nombre"));
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateProductAllowsSameNameForSameProduct() {
        ProductDTO updatedDTO = new ProductDTO();
        updatedDTO.setNombre("Laptop HP");
        updatedDTO.setDescripcion("Nueva descripción");
        updatedDTO.setPrecio(new BigDecimal("899.99"));
        updatedDTO.setStock(20);

        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setNombre("Laptop HP");
        updatedProduct.setDescripcion("Nueva descripción");
        updatedProduct.setPrecio(new BigDecimal("899.99"));
        updatedProduct.setStock(20);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductDTO result = productService.updateProduct(1L, updatedDTO);

        assertNotNull(result);
        assertEquals("Laptop HP", result.getNombre());
        assertEquals("Nueva descripción", result.getDescripcion());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
        verify(productRepository, never()).existsByNombreIgnoreCase(anyString());
    }

    @Test
    void deleteProductSuccessfullyDeletesExistingProduct() {
        when(productRepository.existsById(1L)).thenReturn(true);
        doNothing().when(productRepository).deleteById(1L);

        productService.deleteProduct(1L);

        verify(productRepository, times(1)).existsById(1L);
        verify(productRepository, times(1)).deleteById(1L);
    }

    @Test
    void deleteProductThrowsExceptionWhenProductNotFound() {
        when(productRepository.existsById(999L)).thenReturn(false);

        assertThrows(ProductNotFoundException.class, () -> productService.deleteProduct(999L));
        verify(productRepository, times(1)).existsById(999L);
        verify(productRepository, never()).deleteById(anyLong());
    }

    @Test
    void searchProductsByNameReturnsMatchingProducts() {
        Product product2 = new Product();
        product2.setId(2L);
        product2.setNombre("Laptop Dell");
        product2.setDescripcion("Laptop Dell 14 pulgadas");
        product2.setPrecio(new BigDecimal("699.99"));
        product2.setStock(30);

        when(productRepository.findByNombreContainingIgnoreCase("laptop"))
                .thenReturn(Arrays.asList(product, product2));

        List<ProductDTO> result = productService.searchProductsByName("laptop");

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.getNombre().toLowerCase().contains("laptop")));
        verify(productRepository, times(1)).findByNombreContainingIgnoreCase("laptop");
    }

    @Test
    void searchProductsByNameReturnsEmptyListWhenNoMatches() {
        when(productRepository.findByNombreContainingIgnoreCase("inexistente"))
                .thenReturn(Collections.emptyList());

        List<ProductDTO> result = productService.searchProductsByName("inexistente");

        assertTrue(result.isEmpty());
        verify(productRepository, times(1)).findByNombreContainingIgnoreCase("inexistente");
    }

    @Test
    void getProductsWithStockReturnsOnlyProductsWithAvailableStock() {
        Product productWithStock = new Product();
        productWithStock.setId(2L);
        productWithStock.setNombre("Mouse");
        productWithStock.setDescripcion("Mouse inalámbrico");
        productWithStock.setPrecio(new BigDecimal("29.99"));
        productWithStock.setStock(50);

        when(productRepository.findByStockGreaterThan(0))
                .thenReturn(Arrays.asList(product, productWithStock));

        List<ProductDTO> result = productService.getProductsWithStock();

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(p -> p.getStock() > 0));
        verify(productRepository, times(1)).findByStockGreaterThan(0);
    }

    @Test
    void getProductsWithStockReturnsEmptyListWhenNoStockAvailable() {
        when(productRepository.findByStockGreaterThan(0)).thenReturn(Collections.emptyList());

        List<ProductDTO> result = productService.getProductsWithStock();

        assertTrue(result.isEmpty());
        verify(productRepository, times(1)).findByStockGreaterThan(0);
    }

    @Test
    void getProductsWithLowStockReturnsProductsBelowThreshold() {
        Product lowStockProduct = new Product();
        lowStockProduct.setId(3L);
        lowStockProduct.setNombre("Teclado");
        lowStockProduct.setDescripcion("Teclado mecánico");
        lowStockProduct.setPrecio(new BigDecimal("89.99"));
        lowStockProduct.setStock(5);

        when(productRepository.findProductsWithLowStock(10))
                .thenReturn(Collections.singletonList(lowStockProduct));

        List<ProductDTO> result = productService.getProductsWithLowStock(10);

        assertEquals(1, result.size());
        assertTrue(result.get(0).getStock() <= 10);
        verify(productRepository, times(1)).findProductsWithLowStock(10);
    }

    @Test
    void getProductsWithLowStockReturnsEmptyListWhenAllStockAboveThreshold() {
        when(productRepository.findProductsWithLowStock(5)).thenReturn(Collections.emptyList());

        List<ProductDTO> result = productService.getProductsWithLowStock(5);

        assertTrue(result.isEmpty());
        verify(productRepository, times(1)).findProductsWithLowStock(5);
    }

    @Test
    void updateStockSuccessfullyIncreasesStock() {
        product.setStock(25);
        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setNombre("Laptop HP");
        updatedProduct.setDescripcion("Laptop HP 15.6 pulgadas");
        updatedProduct.setPrecio(new BigDecimal("799.99"));
        updatedProduct.setStock(35);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductDTO result = productService.updateStock(1L, 10);

        assertEquals(35, result.getStock());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateStockSuccessfullyDecreasesStock() {
        product.setStock(25);
        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setNombre("Laptop HP");
        updatedProduct.setDescripcion("Laptop HP 15.6 pulgadas");
        updatedProduct.setPrecio(new BigDecimal("799.99"));
        updatedProduct.setStock(20);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductDTO result = productService.updateStock(1L, -5);

        assertEquals(20, result.getStock());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }

    @Test
    void updateStockThrowsExceptionWhenProductNotFound() {
        when(productRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ProductNotFoundException.class, () -> productService.updateStock(999L, 10));
        verify(productRepository, times(1)).findById(999L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateStockThrowsExceptionWhenResultingStockIsNegative() {
        product.setStock(5);
        when(productRepository.findById(1L)).thenReturn(Optional.of(product));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> productService.updateStock(1L, -10)
        );

        assertTrue(exception.getMessage().contains("Stock insuficiente"));
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void updateStockAllowsStockToBeZero() {
        product.setStock(5);
        Product updatedProduct = new Product();
        updatedProduct.setId(1L);
        updatedProduct.setNombre("Laptop HP");
        updatedProduct.setDescripcion("Laptop HP 15.6 pulgadas");
        updatedProduct.setPrecio(new BigDecimal("799.99"));
        updatedProduct.setStock(0);

        when(productRepository.findById(1L)).thenReturn(Optional.of(product));
        when(productRepository.save(any(Product.class))).thenReturn(updatedProduct);

        ProductDTO result = productService.updateStock(1L, -5);

        assertEquals(0, result.getStock());
        verify(productRepository, times(1)).findById(1L);
        verify(productRepository, times(1)).save(any(Product.class));
    }
}
