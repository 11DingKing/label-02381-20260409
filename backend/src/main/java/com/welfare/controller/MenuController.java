package com.welfare.controller;

import com.welfare.entity.Coupon;
import com.welfare.entity.Order;
import com.welfare.entity.Product;
import com.welfare.entity.User;
import com.welfare.service.CouponService;
import com.welfare.service.ProductService;
import com.welfare.service.ShoppingService;
import com.welfare.service.UserService;
import com.welfare.util.ConsoleUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜单控制器 - 控制台交互入口
 */
public class MenuController {
    
    private static final Logger logger = LoggerFactory.getLogger(MenuController.class);
    
    private final UserService userService = new UserService();
    private final ProductService productService = new ProductService();
    private final CouponService couponService = new CouponService();
    private final ShoppingService shoppingService = new ShoppingService();
    
    private User currentUser = null;
    
    /**
     * 启动菜单系统
     */
    public void start() {
        boolean running = true;
        while (running) {
            if (currentUser == null) {
                running = showLoginMenu();
            } else {
                showMainMenu();
            }
        }
    }
    
    /**
     * 显示登录菜单
     */
    private boolean showLoginMenu() {
        ConsoleUtil.printTitle("企业内部福利购物系统");
        ConsoleUtil.printMenuItem("1", "用户登录");
        ConsoleUtil.printMenuItem("2", "用户注册");
        ConsoleUtil.printMenuItem("0", "退出系统");
        ConsoleUtil.printLine();
        
        String choice = ConsoleUtil.readInput("请选择");
        
        switch (choice) {
            case "1":
                handleLogin();
                break;
            case "2":
                handleRegister();
                break;
            case "0":
                ConsoleUtil.printInfo("感谢使用，再见！");
                return false;
            default:
                ConsoleUtil.printError("无效选项，请重新选择");
        }
        return true;
    }
    
    /**
     * 显示主菜单
     */
    private void showMainMenu() {
        ConsoleUtil.printTitle("主菜单 - 欢迎您，" + currentUser.getName() + 
            " [" + currentUser.getRole().getDescription() + "]");
        
        ConsoleUtil.printMenuItem("1", "商品查询");
        ConsoleUtil.printMenuItem("2", "导出商品Excel");
        ConsoleUtil.printMenuItem("3", "优惠券管理");
        ConsoleUtil.printMenuItem("4", "购物");
        ConsoleUtil.printMenuItem("5", "我的订单");
        
        if (currentUser.isAdmin()) {
            ConsoleUtil.printLine();
            ConsoleUtil.printInfo("管理员功能：");
            ConsoleUtil.printMenuItem("6", "商品维护");
        }
        
        ConsoleUtil.printLine();
        ConsoleUtil.printMenuItem("0", "退出登录");
        ConsoleUtil.printLine();
        
        String choice = ConsoleUtil.readInput("请选择");
        
        switch (choice) {
            case "1":
                handleProductQuery();
                break;
            case "2":
                handleExportExcel();
                break;
            case "3":
                handleCouponMenu();
                break;
            case "4":
                handleShopping();
                break;
            case "5":
                handleMyOrders();
                break;
            case "6":
                if (currentUser.isAdmin()) {
                    handleProductManagement();
                } else {
                    ConsoleUtil.printError("无权限访问");
                }
                break;
            case "0":
                logger.info("用户退出登录: {}", currentUser);
                currentUser = null;
                ConsoleUtil.printInfo("已退出登录");
                break;
            default:
                ConsoleUtil.printError("无效选项，请重新选择");
        }
    }
    
    /**
     * 处理登录
     */
    private void handleLogin() {
        ConsoleUtil.printTitle("用户登录");
        
        String phone = ConsoleUtil.readInput("手机号");
        String password = ConsoleUtil.readInput("密码");
        
        User user = userService.login(phone, password);
        if (user != null) {
            currentUser = user;
            ConsoleUtil.printSuccess("登录成功！欢迎您，" + user.getName());
        } else {
            ConsoleUtil.printError("登录失败：手机号或密码错误");
        }
        ConsoleUtil.pause();
    }
    
    /**
     * 处理注册
     */
    private void handleRegister() {
        ConsoleUtil.printTitle("用户注册");
        ConsoleUtil.printInfo("密码要求：至少8位，必须包含大写字母、小写字母、数字、特殊符号");
        ConsoleUtil.printLine();
        
        String name = ConsoleUtil.readInput("姓名");
        String phone = ConsoleUtil.readInput("手机号");
        String password = ConsoleUtil.readInput("密码");
        
        String result = userService.register(name, phone, password);
        if (result.startsWith("注册成功")) {
            ConsoleUtil.printSuccess(result);
        } else {
            ConsoleUtil.printError(result);
        }
        ConsoleUtil.pause();
    }
    
    /**
     * 处理商品查询
     */
    private void handleProductQuery() {
        ConsoleUtil.printTitle("商品列表");
        
        List<Product> products = productService.findAllOnShelf();
        if (products.isEmpty()) {
            ConsoleUtil.printInfo("暂无上架商品");
        } else {
            System.out.println();
            System.out.printf("  %-6s %-20s %-12s %-8s %s%n", "ID", "名称", "价格(元)", "库存", "描述");
            ConsoleUtil.printLine();
            for (Product product : products) {
                System.out.printf("  %-6d %-20s %-12.2f %-8d %s%n",
                    product.getId(),
                    truncate(product.getName(), 18),
                    product.getPrice(),
                    product.getStock(),
                    truncate(product.getDescription(), 20));
            }
        }
        ConsoleUtil.printLine();
        ConsoleUtil.pause();
    }
    
    /**
     * 处理导出Excel
     */
    private void handleExportExcel() {
        ConsoleUtil.printTitle("导出商品Excel");
        
        String defaultPath = "products_" + System.currentTimeMillis() + ".xlsx";
        String filePath = ConsoleUtil.readInput("文件路径（直接回车使用默认：" + defaultPath + "）");
        
        if (filePath.isEmpty()) {
            filePath = defaultPath;
        }
        
        String result = productService.exportToExcel(filePath);
        if (result.startsWith("导出成功")) {
            ConsoleUtil.printSuccess(result);
        } else {
            ConsoleUtil.printError(result);
        }
        ConsoleUtil.pause();
    }
    
    /**
     * 处理优惠券菜单
     */
    private void handleCouponMenu() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printTitle("优惠券管理");
            ConsoleUtil.printMenuItem("1", "领取优惠券");
            ConsoleUtil.printMenuItem("2", "查看我的优惠券");
            ConsoleUtil.printMenuItem("0", "返回上级");
            ConsoleUtil.printLine();
            
            String choice = ConsoleUtil.readInput("请选择");
            
            switch (choice) {
                case "1":
                    handleReceiveCoupon();
                    break;
                case "2":
                    handleMyCoupons();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    ConsoleUtil.printError("无效选项");
            }
        }
    }
    
    /**
     * 处理领取优惠券
     */
    private void handleReceiveCoupon() {
        ConsoleUtil.printTitle("领取优惠券");
        
        String result = couponService.receiveCoupon(currentUser.getId());
        ConsoleUtil.printSuccess(result);
        ConsoleUtil.pause();
    }
    
    /**
     * 处理查看我的优惠券
     */
    private void handleMyCoupons() {
        ConsoleUtil.printTitle("我的优惠券");
        
        List<Coupon> coupons = couponService.findByUserId(currentUser.getId());
        if (coupons.isEmpty()) {
            ConsoleUtil.printInfo("您还没有优惠券，快去领取吧！");
        } else {
            System.out.println();
            for (Coupon coupon : coupons) {
                System.out.println("  " + coupon.toString());
            }
        }
        ConsoleUtil.printLine();
        ConsoleUtil.pause();
    }
    
    /**
     * 处理购物
     */
    private void handleShopping() {
        ConsoleUtil.printTitle("购物");
        
        // 显示商品列表
        List<Product> products = productService.findAllOnShelf();
        if (products.isEmpty()) {
            ConsoleUtil.printInfo("暂无上架商品");
            ConsoleUtil.pause();
            return;
        }
        
        System.out.println();
        System.out.printf("  %-6s %-20s %-12s %-8s%n", "ID", "名称", "价格(元)", "库存");
        ConsoleUtil.printLine();
        for (Product product : products) {
            System.out.printf("  %-6d %-20s %-12.2f %-8d%n",
                product.getId(),
                truncate(product.getName(), 18),
                product.getPrice(),
                product.getStock());
        }
        ConsoleUtil.printLine();
        
        // 选择商品
        Long productId = ConsoleUtil.readLong("请输入商品ID");
        if (productId == null) {
            ConsoleUtil.printError("无效的商品ID");
            ConsoleUtil.pause();
            return;
        }
        
        Integer quantity = ConsoleUtil.readInteger("请输入购买数量");
        if (quantity == null || quantity <= 0) {
            ConsoleUtil.printError("无效的购买数量");
            ConsoleUtil.pause();
            return;
        }
        
        // 显示可用优惠券
        List<Coupon> coupons = couponService.findUnusedByUserId(currentUser.getId());
        Long couponId = null;
        
        if (!coupons.isEmpty()) {
            ConsoleUtil.printLine();
            ConsoleUtil.printInfo("您有以下可用优惠券：");
            System.out.println();
            for (Coupon coupon : coupons) {
                System.out.println("  " + coupon.toString());
            }
            ConsoleUtil.printLine();
            
            String couponInput = ConsoleUtil.readInput("请输入要使用的优惠券ID（不使用请直接回车）");
            if (!couponInput.isEmpty()) {
                try {
                    couponId = Long.parseLong(couponInput);
                } catch (NumberFormatException e) {
                    ConsoleUtil.printWarning("无效的优惠券ID，将不使用优惠券");
                }
            }
        }
        
        // 创建订单
        String result = shoppingService.createOrder(currentUser.getId(), productId, quantity, couponId);
        System.out.println();
        System.out.println(result);
        ConsoleUtil.pause();
    }
    
    /**
     * 处理我的订单
     */
    private void handleMyOrders() {
        ConsoleUtil.printTitle("我的订单");
        
        List<Order> orders = shoppingService.findByUserId(currentUser.getId());
        if (orders.isEmpty()) {
            ConsoleUtil.printInfo("您还没有订单");
        } else {
            System.out.println();
            for (Order order : orders) {
                System.out.println("  " + order.toString());
            }
        }
        ConsoleUtil.printLine();
        ConsoleUtil.pause();
    }
    
    /**
     * 处理商品维护（管理员）
     */
    private void handleProductManagement() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printTitle("商品维护（管理员）");
            ConsoleUtil.printMenuItem("1", "查看所有商品");
            ConsoleUtil.printMenuItem("2", "添加商品");
            ConsoleUtil.printMenuItem("3", "修改商品");
            ConsoleUtil.printMenuItem("4", "删除商品");
            ConsoleUtil.printMenuItem("5", "上架商品");
            ConsoleUtil.printMenuItem("6", "下架商品");
            ConsoleUtil.printMenuItem("0", "返回上级");
            ConsoleUtil.printLine();
            
            String choice = ConsoleUtil.readInput("请选择");
            
            switch (choice) {
                case "1":
                    handleViewAllProducts();
                    break;
                case "2":
                    handleAddProduct();
                    break;
                case "3":
                    handleUpdateProduct();
                    break;
                case "4":
                    handleDeleteProduct();
                    break;
                case "5":
                    handleOnShelf();
                    break;
                case "6":
                    handleOffShelf();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    ConsoleUtil.printError("无效选项");
            }
        }
    }
    
    /**
     * 查看所有商品（管理员）
     */
    private void handleViewAllProducts() {
        ConsoleUtil.printTitle("所有商品");
        
        List<Product> products = productService.findAll();
        if (products.isEmpty()) {
            ConsoleUtil.printInfo("暂无商品");
        } else {
            System.out.println();
            System.out.printf("  %-6s %-20s %-12s %-8s %-8s %s%n", "ID", "名称", "价格(元)", "库存", "状态", "描述");
            ConsoleUtil.printLine();
            for (Product product : products) {
                System.out.printf("  %-6d %-20s %-12.2f %-8d %-8s %s%n",
                    product.getId(),
                    truncate(product.getName(), 18),
                    product.getPrice(),
                    product.getStock(),
                    product.getStatus().getDescription(),
                    truncate(product.getDescription(), 20));
            }
        }
        ConsoleUtil.printLine();
        ConsoleUtil.pause();
    }
    
    /**
     * 添加商品
     */
    private void handleAddProduct() {
        ConsoleUtil.printTitle("添加商品");
        
        String name = ConsoleUtil.readInput("商品名称");
        Double price = ConsoleUtil.readDouble("商品价格");
        Integer stock = ConsoleUtil.readInteger("商品库存");
        String description = ConsoleUtil.readInput("商品描述");
        
        if (price == null || price <= 0) {
            ConsoleUtil.printError("价格必须大于0");
            ConsoleUtil.pause();
            return;
        }
        if (stock == null || stock < 0) {
            ConsoleUtil.printError("库存不能为负数");
            ConsoleUtil.pause();
            return;
        }
        
        String result = productService.addProduct(name, BigDecimal.valueOf(price), stock, description);
        if (result.startsWith("商品添加成功")) {
            ConsoleUtil.printSuccess(result);
        } else {
            ConsoleUtil.printError(result);
        }
        ConsoleUtil.pause();
    }
    
    /**
     * 修改商品
     */
    private void handleUpdateProduct() {
        ConsoleUtil.printTitle("修改商品");
        
        Long id = ConsoleUtil.readLong("商品ID");
        if (id == null) {
            ConsoleUtil.printError("无效的商品ID");
            ConsoleUtil.pause();
            return;
        }
        
        Product product = productService.findById(id);
        if (product == null) {
            ConsoleUtil.printError("商品不存在");
            ConsoleUtil.pause();
            return;
        }
        
        ConsoleUtil.printInfo("当前商品信息：" + product);
        ConsoleUtil.printInfo("直接回车表示不修改该项");
        
        String name = ConsoleUtil.readInput("新名称");
        String priceStr = ConsoleUtil.readInput("新价格");
        String stockStr = ConsoleUtil.readInput("新库存");
        String description = ConsoleUtil.readInput("新描述");
        
        BigDecimal price = null;
        Integer stock = null;
        
        if (!priceStr.isEmpty()) {
            try {
                price = new BigDecimal(priceStr);
            } catch (NumberFormatException e) {
                ConsoleUtil.printError("价格格式错误");
                ConsoleUtil.pause();
                return;
            }
        }
        if (!stockStr.isEmpty()) {
            try {
                stock = Integer.parseInt(stockStr);
            } catch (NumberFormatException e) {
                ConsoleUtil.printError("库存格式错误");
                ConsoleUtil.pause();
                return;
            }
        }
        
        String result = productService.updateProduct(id, 
            name.isEmpty() ? null : name,
            price,
            stock,
            description.isEmpty() ? null : description);
        
        if (result.startsWith("商品修改成功")) {
            ConsoleUtil.printSuccess(result);
        } else {
            ConsoleUtil.printError(result);
        }
        ConsoleUtil.pause();
    }
    
    /**
     * 删除商品
     */
    private void handleDeleteProduct() {
        ConsoleUtil.printTitle("删除商品");
        
        Long id = ConsoleUtil.readLong("商品ID");
        if (id == null) {
            ConsoleUtil.printError("无效的商品ID");
            ConsoleUtil.pause();
            return;
        }
        
        if (ConsoleUtil.confirm("确认删除商品ID=" + id + "吗？")) {
            String result = productService.deleteProduct(id);
            if (result.startsWith("商品删除成功")) {
                ConsoleUtil.printSuccess(result);
            } else {
                ConsoleUtil.printError(result);
            }
        } else {
            ConsoleUtil.printInfo("已取消删除");
        }
        ConsoleUtil.pause();
    }
    
    /**
     * 上架商品
     */
    private void handleOnShelf() {
        ConsoleUtil.printTitle("上架商品");
        
        Long id = ConsoleUtil.readLong("商品ID");
        if (id == null) {
            ConsoleUtil.printError("无效的商品ID");
            ConsoleUtil.pause();
            return;
        }
        
        String result = productService.onShelf(id);
        if (result.startsWith("商品上架成功")) {
            ConsoleUtil.printSuccess(result);
        } else {
            ConsoleUtil.printError(result);
        }
        ConsoleUtil.pause();
    }
    
    /**
     * 下架商品
     */
    private void handleOffShelf() {
        ConsoleUtil.printTitle("下架商品");
        
        Long id = ConsoleUtil.readLong("商品ID");
        if (id == null) {
            ConsoleUtil.printError("无效的商品ID");
            ConsoleUtil.pause();
            return;
        }
        
        String result = productService.offShelf(id);
        if (result.startsWith("商品下架成功")) {
            ConsoleUtil.printSuccess(result);
        } else {
            ConsoleUtil.printError(result);
        }
        ConsoleUtil.pause();
    }
    
    /**
     * 截断字符串
     */
    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}
