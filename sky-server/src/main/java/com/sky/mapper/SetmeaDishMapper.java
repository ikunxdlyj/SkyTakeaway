package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author Mtz
 * @version 1.0
 * @2023/9/816:20
 * @function
 * @comment
 */
@Mapper
public interface SetmeaDishMapper {

    /*
    根据菜品id查询对应的套餐id
     */
    List<Long> getSetmealIdsByDishIds(List<Long> dishIds);
}
