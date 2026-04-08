package com.welfare.service;

import com.welfare.BaseTest;
import com.welfare.entity.Product;
import com.welfare.entity.enums.ProductStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * 商品服务测试类
 */
@DisplayName("商品服务测试")
class ProductServiceTest extends BaseTest {
    
    private ProductService productService;
    
    @BeforeEach
    void setUp() {
        productService = new ProductService();
    }
    
    @Nested
    @DisplayName("添加商品测试")
    class AddProductTest {
        
        @Test
        @DisplayName("正常添加商品 - 应该成功")
        void addProduct_withValidData_shouldSucceed() {
            String result = productService.addProduct("测试商品", new BigDecimal("99.99"), 100, "商品描述");
            
            assertThat(result).contains("商品添加成功");
            assertThat(result).contains("商品ID为");
        }
        
        @Test
        @DisplayName("商品名称为空 - 应该失败")
        void addProduct_withEmptyName_shouldFail() {
            String result = productService.addProduct("", new BigDecimal("99.99"), 100, "描述");
            
            assertThat(result).contains("商品名称不能为空");
        }
        
        @Test
        @DisplayName("商品名称为null - 应该失败")
        void addProduct_withNullName_shouldFail() {
            String result = productService.addProduct(null, new BigDecimal("99.99"), 100, "描述");
            
            assertThat(result).contains("商品名称不能为空");
        }
        
        @Test
        @DisplayName("价格为0 - 应该失败")
        void addProduct_withZeroPrice_shouldFail() {
            String result = productService.addProduct("测试商品", BigDecimal.ZERO, 100, "描述");
            
            assertThat(result).contains("商品价格必须大于0");
        }
        
        @Test
        @DisplayName("价格为负数 - 应该失败")
        void addProduct_withNegativePrice_shouldFail() {
            String result = productService.addProduct("测试商品", new BigDecimal("-10"), 100, "描述");
            
            assertThat(result).contains("商品价格必须大于0");
        }
        
        @Test
        @DisplayName("价格为null - 应该失败")
        void addProduct_withNullPrice_shouldFail() {
            String result = productService.addProduct("测试商品", null, 100, "描述");
            
            assertThat(result).contains("商品价格必须大于0");
        }
        
        @Test
        @DisplayName("库存为负数 - 应该失败")
        void addProduct_withNegativeStock_shouldFail() {
            String result = productService.addProduct("测试商品", new BigDecimal("99.99"), -1, "描述");
            
            assertThat(result).contains("商品库存不能为负数");
        }
        
        @Test
        @DisplayName("库存为null - 应该失败")
        void addProduct_withNullStock_shouldFail() {
            String result = productService.addProduct("测试商品", new BigDecimal("99.99"), null, "描述");
            
            assertThat(result).contains("商品库存不能为负数");
        }
        
        @Test
        @DisplayName("描述为null - 应该成功（描述可选）")
        void addProduct_withNullDescription_shouldSucceed() {
            String result = productService.addProduct("测试商品", new BigDecimal("99.99"), 100, null);
            
            assertThat(result).contains("商品添加成功");
        }
    }
    
    @Nested
    @DisplayName("修改商品测试")
    class UpdateProductTest {
        
        private Long productId;
        
        @BeforeEach
        void addProduct() {
            productService.addProduct("原商品", new BigDecimal("50.00"), 50, "原描述");
            productId = 1L;
        }
        
        @Test
        @DisplayName("修改商品名称 - 应该成功")
        void updateProduct_name_shouldSucceed() {
            String result = productService.updateProduct(productId, "新商品名", null, null, null);
            
            assertThat(result).contains("商品修改成功");
            Product product = productService.findById(productId);
            assertThat(product.getName()).isEqualTo("新商品名");
        }
        
        @Test
        @DisplayName("修改商品价格 - 应该成功")
        void updateProduct_price_shouldSucceed() {
            String result = productService.updateProduct(productId, null, new BigDecimal("100.00"), null, null);
            
            assertThat(result).contains("商品修改成功");
            Product product = productService.findById(productId);
            assertThat(product.getPrice()).isEqualByComparingTo(new BigDecimal("100.00"));
        }
        
        @Test
        @DisplayName("修改商品库存 - 应该成功")
        void updateProduct_stock_shouldSucceed() {
            String result = productService.updateProduct(productId, null, null, 200, null);
            
            assertThat(result).contains("商品修改成功");
            Product product = productService.findById(productId);
            assertThat(product.getStock()).isEqualTo(200);
        }
        
        @Test
        @DisplayName("修改不存在的商品 - 应该失败")
        void updateProduct_nonExistent_shouldFail() {
            String result = productService.updateProduct(999L, "新名称", null, null, null);
            
            assertThat(result).contains("商品不存在");
        }
    }
    
    @Nested
    @DisplayName("删除商品测试")
    class DeleteProductTest {
        
        @Test
        @DisplayName("删除存在的商品 - 应该成功")
        void deleteProduct_existing_shouldSucceed() {
            productService.addProduct("测试商品", new BigDecimal("99.99"), 100, "描述");
            
            String result = productService.deleteProduct(1L);
            
            assertThat(result).contains("商品删除成功");
            assertThat(productService.findById(1L)).isNull();
        }
        
        @Test
        @DisplayName("删除不存在的商品 - 应该失败")
        void deleteProduct_nonExistent_shouldFail() {
            String result = productService.deleteProduct(999L);
            
            assertThat(result).contains("商品不存在");
        }
    }
    
    @Nested
    @DisplayName("上下架商品测试")
    class ShelfTest {
        
        private Long productId;
        
        @BeforeEach
        void addProduct() {
            productService.addProduct("测试商品", new BigDecimal("99.99"), 100, "描述");
            productId = 1L;
        }
        
        @Test
        @DisplayName("下架商品 - 应该成功")
        void offShelf_shouldSucceed() {
            String result = productService.offShelf(productId);
            
            assertThat(result).contains("商品下架成功");
            Product product = productService.findById(productId);
            assertThat(product.getStatus()).isEqualTo(ProductStatus.OFF_SHELF);
            assertThat(product.isOnShelf()).isFalse();
        }
        
        @Test
        @DisplayName("上架商品 - 应该成功")
        void onShelf_shouldSucceed() {
            productService.offShelf(productId);
            
            String result = productService.onShelf(productId);
            
            assertThat(result).contains("商品上架成功");
            Product product = productService.findById(productId);
            assertThat(product.getStatus()).isEqualTo(ProductStatus.ON_SHELF);
            assertThat(product.isOnShelf()).isTrue();
        }
        
        @Test
        @DisplayName("上架不存在的商品 - 应该失败")
        void onShelf_nonExistent_shouldFail() {
            String result = productService.onShelf(999L);
            
            assertThat(result).contains("商品不存在");
        }
        
        @Test
        @DisplayName("下架不存在的商品 - 应该失败")
        void offShelf_nonExistent_shouldFail() {
            String result = productService.offShelf(999L);
            
            assertThat(result).contains("商品不存在");
        }
    }
    
    @Nested
    @DisplayName("查询商品测试")
    class QueryProductTest {
        
        @BeforeEach
        void addProducts() {
            productService.addProduct("商品1", new BigDecimal("10.00"), 10, "描述1");
            productService.addProduct("商品2", new BigDecimal("20.00"), 20, "描述2");
            productService.addProduct("商品3", new BigDecimal("30.00"), 30, "描述3");
            productService.offShelf(3L); // 下架商品3
        }
        
        @Test
        @DisplayName("查询所有上架商品 - 应该只返回上架的")
        void findAllOnShelf_shouldReturnOnlyOnShelf() {
            List<Product> products = productService.findAllOnShelf();
            
            assertThat(products).hasSize(2);
            assertThat(products).allMatch(Product::isOnShelf);
        }
        
        @Test
        @DisplayName("查询所有商品 - 应该返回全部")
        void findAll_shouldReturnAll() {
            List<Product> products = productService.findAll();
            
            assertThat(products).hasSize(3);
        }
        
        @Test
        @DisplayName("根据ID查找商品 - 应该成功")
        void findById_shouldReturnProduct() {
            Product product = productService.findById(1L);
            
            assertThat(product).isNotNull();
            assertThat(product.getName()).isEqualTo("商品1");
        }
    }
    
    @Nested
    @DisplayName("库存操作测试")
    class StockTest {
        
        @BeforeEach
        void addProduct() {
            productService.addProduct("测试商品", new BigDecimal("99.99"), 10, "描述");
        }
        
        @Test
        @DisplayName("减少库存 - 应该成功")
        void reduceStock_shouldSucceed() {
            boolean result = productService.reduceStock(1L, 5);
            
            assertThat(result).isTrue();
            assertThat(productService.findById(1L).getStock()).isEqualTo(5);
        }
        
        @Test
        @DisplayName("减少库存超过现有 - 应该失败")
        void reduceStock_exceedingStock_shouldFail() {
            boolean result = productService.reduceStock(1L, 15);
            
            assertThat(result).isFalse();
            assertThat(productService.findById(1L).getStock()).isEqualTo(10);
        }
        
        @Test
        @DisplayName("减少不存在商品的库存 - 应该失败")
        void reduceStock_nonExistent_shouldFail() {
            boolean result = productService.reduceStock(999L, 5);
            
            assertThat(result).isFalse();
        }
    }
    
    @Nested
    @DisplayName("导出Excel测试")
    class ExportTest {
        
        @TempDir
        Path tempDir;
        
        @Test
        @DisplayName("导出商品到Excel - 应该成功")
        void exportToExcel_shouldSucceed() {
            productService.addProduct("商品1", new BigDecimal("10.00"), 10, "描述1");
            productService.addProduct("商品2", new BigDecimal("20.00"), 20, "描述2");
            
            String filePath = tempDir.resolve("products.xlsx").toString();
            String result = productService.exportToExcel(filePath);
            
            assertThat(result).contains("导出成功");
        }
        
        @Test
        @DisplayName("没有上架商品时导出 - 应该失败")
        void exportToExcel_noProducts_shouldFail() {
            String filePath = tempDir.resolve("products.xlsx").toString();
            String result = productService.exportToExcel(filePath);
            
            assertThat(result).contains("没有上架商品");
        }
    }
}
