package com.sky.service;

import com.sky.dto.ShoppingCartDTO;
import com.sky.entity.ShoppingCart;

import java.util.List;

/**
 * @author Mtz
 * @version 1.0
 * @2023/9/1215:15
 * @function
 * @comment
 */
public interface ShoppingCartService {

    /*
    添加购物车
     */

    void addShoppingCart(ShoppingCartDTO shoppingCartDTO);

    List<ShoppingCart> showShoppingCart();

    void cleanShoppingCart();
}
