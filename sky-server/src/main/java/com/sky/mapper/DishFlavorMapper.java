package com.sky.mapper;

import com.sky.entity.DishFlavor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @date: 2023/2/23 15:28
 * @author: linying
 */
@Mapper
public interface DishFlavorMapper {

    void insert(DishFlavor dishFlavor);

    void batchInsert(@Param("dishFlavors") List<DishFlavor> dishFlavors);

    void delete(List<Long> dishIds);

    List<DishFlavor> findByDishId(Long dishId);

    List<DishFlavor> findByDishIds(List<Long> dishIds);
}
