package com.sky.controller.admin;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.result.Result;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import io.swagger.annotations.ApiOperation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @date: 2023/2/23 13:57
 * @author: linying
 */
@RestController
@RequestMapping("/admin/dish")
@Slf4j
@Tag(name = "菜品相关接口")
public class DishController {

    @Autowired
    private DishService dishService;

    @GetMapping("/page")
    public Result<PageResult> page(DishPageQueryDTO dishPageQueryDTO) {
        PageResult pageResult = dishService.page(dishPageQueryDTO);
        return Result.success(pageResult);
    }


    @PostMapping
    public Result save(@RequestBody DishDTO dishDTO) {
        dishService.save(dishDTO);
        return Result.success();
    }


    @DeleteMapping
    public Result delete(@RequestParam List<Long> ids) {
        // 方法1，使用string字符串接收参数 id,id,id
        // 使用string的split方法 进行字符串分割，根据“，”进行分割
        // String[] idArray = ids.split(",");
        // List<String> idList = Arrays.asList(idArray);

        // 方法2 直接使用list数组接收“id,id,id”数据，必须加上@RequestParam
        dishService.delete(ids);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<DishVO> getById(@PathVariable Long id) {
        DishVO dishVO = dishService.getById(id);
        return Result.success(dishVO);
    }

    @PutMapping
    public Result edit(@RequestBody DishDTO dishDTO) {
        dishService.edit(dishDTO);
        return Result.success();
    }

    @GetMapping("/list")
    public Result listByCategory(Long categoryId) {

        List<DishVO> list = dishService.getByCategory(categoryId);

        return Result.success(list);
    }

    /**
     * 菜品的起售停售
     *
     * @param status
     * @param id
     * @return
     */
    @PostMapping("/status/{status}")
    @ApiOperation("菜品的起售停售")
    public Result startOrStop(@PathVariable Integer status, Long id) {
        log.info("菜品的起售停售：{},{}", status == 1 ? "起售" : "停售", id);
        dishService.startOrStop(status,id);
        return Result.success();
    }
}
