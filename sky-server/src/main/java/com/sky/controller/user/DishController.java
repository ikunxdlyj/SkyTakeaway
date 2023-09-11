package com.sky.controller.user;

import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @date: 2023/2/23 13:57
 * @author: linying
 */
@RestController("userDishController")
@RequestMapping("/user/dish")
@Slf4j
@Tag(name = "菜品相关接口")
public class DishController {

    @Autowired
    private DishService dishService;


    @GetMapping("/list")
    public Result listByCategory(Long categoryId) {
        List<DishVO> list = dishService.getByCategory(categoryId);
        return Result.success(list);
    }


}
