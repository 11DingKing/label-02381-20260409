package com.welfare.service;

import com.welfare.entity.Product;
import com.welfare.entity.enums.ProductStatus;
import com.welfare.repository.ProductRepository;
import com.welfare.util.ExcelExporter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * 商品服务
 */
public class ProductService {
    
    private static final Logger logger = LoggerFactory.getLogger(ProductService.class);
    private final ProductRepository productRepository = ProductRepository.getInstance();
    
    /**
     * 添加商品
     */
    public String addProduct(String name, BigDecimal price, Integer stock, String description) {
        logger.debug("开始添加商品: name={}, price={}, stock={}", name, price, stock);
        
        // 参数校验
        if (name == null || name.trim().isEmpty()) {
            logger.warn("添加商品失败：商品名称为空");
            return "添加失败：商品名称不能为空";
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            logger.warn("添加商品失败：价格无效, price={}", price);
            return "添加失败：商品价格必须大于0";
        }
        if (stock == null || stock < 0) {
            logger.warn("添加商品失败：库存无效, stock={}", stock);
            return "添加失败：商品库存不能为负数";
        }
        
        Product product = new Product();
        product.setName(name.trim());
        product.setPrice(price);
        product.setStock(stock);
        product.setDescription(description != null ? description.trim() : "");
        product.setStatus(ProductStatus.ON_SHELF);
        
        productRepository.save(product);
        logger.info("商品添加成功: productId={}, name={}, price={}, stock={}", 
            product.getId(), product.getName(), product.getPrice(), product.getStock());
        
        return "商品添加成功！商品ID为：" + product.getId();
    }
    
    /**
     * 修改商品
     */
    public String updateProduct(Long id, String name, BigDecimal price, Integer stock, String description) {
        logger.debug("开始修改商品: id={}", id);
        
        Product product = productRepository.findById(id);
        if (product == null) {
            logger.warn("修改商品失败：商品不存在, id={}", id);
            return "修改失败：商品不存在";
        }
        
        StringBuilder changes = new StringBuilder();
        if (name != null && !name.trim().isEmpty()) {
            changes.append("name:").append(product.getName()).append("->").append(name.trim()).append(" ");
            product.setName(name.trim());
        }
        if (price != null && price.compareTo(BigDecimal.ZERO) > 0) {
            changes.append("price:").append(product.getPrice()).append("->").append(price).append(" ");
            product.setPrice(price);
        }
        if (stock != null && stock >= 0) {
            changes.append("stock:").append(product.getStock()).append("->").append(stock).append(" ");
            product.setStock(stock);
        }
        if (description != null) {
            product.setDescription(description.trim());
        }
        
        productRepository.update(product);
        logger.info("商品修改成功: productId={}, changes=[{}]", id, changes.toString().trim());
        
        return "商品修改成功！";
    }
    
    /**
     * 删除商品
     */
    public String deleteProduct(Long id) {
        logger.debug("开始删除商品: id={}", id);
        
        Product product = productRepository.findById(id);
        if (product == null) {
            logger.warn("删除商品失败：商品不存在, id={}", id);
            return "删除失败：商品不存在";
        }
        
        productRepository.delete(id);
        logger.info("商品删除成功: productId={}, name={}", id, product.getName());
        
        return "商品删除成功！";
    }
    
    /**
     * 上架商品
     */
    public String onShelf(Long id) {
        logger.debug("开始上架商品: id={}", id);
        
        Product product = productRepository.findById(id);
        if (product == null) {
            logger.warn("上架商品失败：商品不存在, id={}", id);
            return "操作失败：商品不存在";
        }
        
        product.setStatus(ProductStatus.ON_SHELF);
        productRepository.update(product);
        logger.info("商品上架成功: productId={}, name={}", id, product.getName());
        
        return "商品上架成功！";
    }
    
    /**
     * 下架商品
     */
    public String offShelf(Long id) {
        logger.debug("开始下架商品: id={}", id);
        
        Product product = productRepository.findById(id);
        if (product == null) {
            logger.warn("下架商品失败：商品不存在, id={}", id);
            return "操作失败：商品不存在";
        }
        
        product.setStatus(ProductStatus.OFF_SHELF);
        productRepository.update(product);
        logger.info("商品下架成功: productId={}, name={}", id, product.getName());
        
        return "商品下架成功！";
    }
    
    /**
     * 查询所有上架商品
     */
    public List<Product> findAllOnShelf() {
        List<Product> products = productRepository.findAllOnShelf();
        logger.debug("查询上架商品: count={}", products.size());
        return products;
    }
    
    /**
     * 查询所有商品（管理员）
     */
    public List<Product> findAll() {
        List<Product> products = productRepository.findAll();
        logger.debug("查询所有商品: count={}", products.size());
        return products;
    }
    
    /**
     * 根据ID查找商品
     */
    public Product findById(Long id) {
        logger.debug("查找商品: id={}", id);
        return productRepository.findById(id);
    }
    
    /**
     * 导出商品到Excel
     */
    public String exportToExcel(String filePath) {
        List<Product> products = productRepository.findAllOnShelf();
        if (products.isEmpty()) {
            return "导出失败：没有上架商品";
        }
        
        try {
            ExcelExporter.exportProducts(products, filePath);
            logger.info("商品导出Excel成功: path={}", filePath);
            return "导出成功！文件路径：" + filePath;
        } catch (Exception e) {
            logger.error("商品导出Excel失败", e);
            return "导出失败：" + e.getMessage();
        }
    }
    
    /**
     * 减少库存
     */
    public boolean reduceStock(Long productId, int quantity) {
        logger.debug("开始减少库存: productId={}, quantity={}", productId, quantity);
        
        Product product = productRepository.findById(productId);
        if (product == null) {
            logger.warn("减少库存失败：商品不存在, productId={}", productId);
            return false;
        }
        if (product.getStock() < quantity) {
            logger.warn("减少库存失败：库存不足, productId={}, currentStock={}, requestedQuantity={}", 
                productId, product.getStock(), quantity);
            return false;
        }
        
        int oldStock = product.getStock();
        product.setStock(oldStock - quantity);
        productRepository.update(product);
        logger.info("库存减少成功: productId={}, oldStock={}, newStock={}, reduced={}", 
            productId, oldStock, product.getStock(), quantity);
        return true;
    }
}
