package com.sky.controller.admin;

import com.sky.result.Result;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

/**
 * @author Mtz
 * @version 1.0
 * @2023/9/916:58
 * @function
 * @comment
 */
@RestController("adminShopController")
@RequestMapping("/admin/shop")
@Slf4j
public class ShopController {

    @Autowired
    private RedisTemplate redisTemplate;

    /*
    设置店铺的营业状态
     */

    @PutMapping("/{status}")
    @ApiOperation("设置店铺的营业状态")
    public Result setStaus(@PathVariable Integer status) {
        System.out.println("................................"+status);

        log.info("设置店铺的营业状态：{}", status == 1 ? "营业中" : "打样中");
        redisTemplate.opsForValue().set("SHOP_STATUS", status);
        return Result.success();
    }

    @GetMapping("/{status}")
    @ApiOperation("设置店铺的营业状态")
    public Result getStaus() {
        Integer status = (Integer) redisTemplate.opsForValue().get("SHOP_STATUS");
        log.info("获取店铺的营业状态：{}", status == 1 ? "营业中" : "打样中");
        return Result.success(status);
    }
}
