package com.sky.service;

import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.result.PageResult;
import com.sky.vo.DishVO;

import java.util.List;

/**
 * @date: 2023/2/23 13:58
 * @author: linying
 */
public interface DishService {
    PageResult page(DishPageQueryDTO dishPageQueryDTO);

    void save(DishDTO dishDTO);

    void delete(List<Long> ids);

    DishVO getById(Long id);

    void edit(DishDTO dishDTO);

    List<DishVO> getByCategory(Long categoryId);

    /**
     * 菜品的起售停售
     * @param status
     * @param id
     */
    void startOrStop(Integer status, Long id);
}
