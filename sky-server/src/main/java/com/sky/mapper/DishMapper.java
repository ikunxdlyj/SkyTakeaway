package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

/**
 * @date: 2023/2/22 9:32
 * @author: linying
 */
@Mapper
public interface DishMapper {
    Integer countByCategoryId(Long id);

    List<DishVO> page(DishPageQueryDTO dishPageQueryDTO);

    @AutoFill(OperationType.INSERT)
    void insert(Dish dish);

    void delete(List<Long> ids);

    Long countByIdsAndStatus(List<Long> ids, Integer status);

    Dish findById(Long id);

    void update(Dish dish);

    List<DishVO> findByCategoryId(Long categoryId);

    List<Dish> findByIds(List<Long> dishIds);

    /**
     * 根据条件统计菜品数量
     * @param map
     * @return
     */
    Integer countByMap(Map map);
}
