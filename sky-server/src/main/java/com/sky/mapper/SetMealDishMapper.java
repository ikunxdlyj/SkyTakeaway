package com.sky.mapper;

import com.sky.entity.SetmealDish;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @date: 2023/2/24 9:27
 * @author: linying
 */
@Mapper
public interface SetMealDishMapper {

    /**
     * 根据菜品ids查询套餐的数量
     *
     * @param dishIds
     * @return
     */
    Integer countByDishIds(@Param("dishIds") List<Long> dishIds);

    /**
     * 批量保存套餐和菜品的关联关系
     *
     * @param setmealDishes
     */
    void insertBatch(List<SetmealDish> setmealDishes);

    /**
     * 根据套餐id删除套餐和菜品的关联关系
     *
     * @param setMealIds
     */
    void deleteBySetmealIds(List<Long> setMealIds);

    List<SetmealDish> findBySetMealId(Long setmealId);

    void deleteBySetmealId(Long setmealId);

    /**
     * 根据菜品id查询菜品对应套餐关系
     * @param id
     * @return
     */
    @Select("select * from setmeal_dish where dish_id = #{id}")
    SetmealDish getSetmealDishByDishId(Long id);
}
