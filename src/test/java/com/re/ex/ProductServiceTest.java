package com.re.ex;

import com.re.ex.entity.Product;
import com.re.ex.repository.ProductRepository;
import com.re.ex.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository productRepository;

    @InjectMocks
    private ProductService productService;

    @Test
    void testAddStock_HappyPath() {
        Product product = new Product(1L, "Laptop", 10);
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        productService.updateStock(String.valueOf(1L), 5); // thêm 5

        assertThat(product.getStock()).isEqualTo(15);
        verify(productRepository).save(product);
    }

    @Test
    void testSubtractStock_HappyPath() {
        Product product = new Product(1L, "Laptop", 10);
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        productService.updateStock(String.valueOf(1L), -3); // trừ 3

        assertThat(product.getStock()).isEqualTo(7);
        verify(productRepository).save(product);
    }

    @Test
    void testSubtractStockMoreThanAvailable_UnhappyPath() {
        Product product = new Product(1L, "Laptop", 2);
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock(String.valueOf(1L), -5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Not enough stock");
        verify(productRepository, never()).save(any());
    }

    @Test
    void testUpdateStockForNonExistingProduct_UnhappyPath() {
        when(productRepository.findById(99)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock(String.valueOf(99L), 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Product not found");
        verify(productRepository, never()).save(any());
    }

    @Test
    void testSaveCalledAfterUpdate() {
        Product product = new Product(1L, "Laptop", 10);
        when(productRepository.findById(1)).thenReturn(Optional.of(product));

        productService.updateStock(String.valueOf(1L), 2);

        verify(productRepository, times(1)).save(product);
    }
}

