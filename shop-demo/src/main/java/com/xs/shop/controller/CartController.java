package com.xs.shop.controller;

import com.xs.shop.dto.CartItemDTO;
import com.xs.shop.entity.CartItem;
import com.xs.shop.entity.Product;
import com.xs.shop.exception.BusinessException;
import com.xs.shop.mapper.ProductMapper;
import com.xs.shop.service.CartService;
import com.xs.shop.vo.CartItemVO;
import com.xs.shop.vo.Result;
import com.xs.shop.vo.UserVO;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * 购物车控制器
 * @author xs
 * @since 2026-03-04
 */
@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private ProductMapper productMapper;

    /**
     * 获取当前登录用户
     */
    private UserVO getCurrentUser(HttpSession session) {
        UserVO user = (UserVO) session.getAttribute("currentUser");
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        return user;
    }

    /**
     * 添加商品到购物车
     */
    @PostMapping("/add")
    public Result<Void> add(@RequestBody CartItemDTO dto, HttpSession session) {
        UserVO user = getCurrentUser(session);
        cartService.addToCart(user.getId(), dto.getProductId(), dto.getQuantity());
        return Result.success();
    }

    /**
     * 查询购物车
     */
    @GetMapping("/list")
    public Result<List<CartItemVO>> list(HttpSession session) {
        UserVO user = getCurrentUser(session);
        List<CartItem> items = cartService.getCartItems(user.getId());
        List<CartItemVO> result = convertToVO(items);
        return Result.success(result);
    }

    /**
     * 更新购物车商品数量
     */
    @PutMapping("/update")
    public Result<Void> update(@RequestBody CartItemDTO dto, HttpSession session) {
        UserVO user = getCurrentUser(session);
        cartService.updateQuantity(user.getId(), dto.getProductId(), dto.getQuantity());
        return Result.success();
    }

    /**
     * 删除购物车商品
     */
    @DeleteMapping("/remove/{productId}")
    public Result<Void> remove(@PathVariable Long productId, HttpSession session) {
        UserVO user = getCurrentUser(session);
        cartService.removeFromCart(user.getId(), productId);
        return Result.success();
    }

    /**
     * 清空购物车
     */
    @PostMapping("/clear")
    public Result<Void> clear(HttpSession session) {
        UserVO user = getCurrentUser(session);
        cartService.clearCart(user.getId());
        return Result.success();
    }

    /**
     * 更新商品选中状态
     */
    @PutMapping("/check/{productId}")
    public Result<Void> check(@PathVariable Long productId,
                              @RequestParam Integer checked,
                              HttpSession session) {
        UserVO user = getCurrentUser(session);
        List<Long> productIds = new ArrayList<>();
        productIds.add(productId);
        cartService.batchUpdateChecked(user.getId(), productIds, checked);
        return Result.success();
    }

    /**
     * 全选/取消全选
     */
    @PutMapping("/check-all")
    public Result<Void> checkAll(@RequestParam Integer checked, HttpSession session) {
        UserVO user = getCurrentUser(session);
        List<CartItem> items = cartService.getCartItems(user.getId());
        List<Long> productIds = new ArrayList<>();
        for (CartItem item : items) {
            productIds.add(item.getProductId());
        }
        cartService.batchUpdateChecked(user.getId(), productIds, checked);
        return Result.success();
    }

    /**
     * 获取选中的购物车商品
     */
    @GetMapping("/checked")
    public Result<List<CartItemVO>> getChecked(HttpSession session) {
        UserVO user = getCurrentUser(session);
        List<CartItem> items = cartService.getCheckedCartItems(user.getId());
        List<CartItemVO> result = convertToVO(items);
        return Result.success(result);
    }

    /**
     * 转换为 VO
     */
    private List<CartItemVO> convertToVO(List<CartItem> items) {
        List<CartItemVO> result = new ArrayList<>();
        for (CartItem item : items) {
            Product product = productMapper.selectById(item.getProductId());
            CartItemVO vo = new CartItemVO();
            BeanUtils.copyProperties(item, vo);
            if (product != null) {
                vo.setProductName(product.getName());
                vo.setProductImage(product.getImage());
                vo.setProductPrice(product.getPrice());
                vo.setStock(product.getStock());
                vo.setTotalPrice(product.getPrice().multiply(java.math.BigDecimal.valueOf(item.getQuantity())));
            }
            result.add(vo);
        }
        return result;
    }
}
