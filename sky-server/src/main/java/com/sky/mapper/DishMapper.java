package com.sky.mapper;

import com.sky.annotation.AutoFill;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Dish;
import com.sky.enumeration.OperationType;
import com.sky.vo.DishVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

/**
 * @date: 2023/2/22 9:32
 * @author: linying
 */
@Mapper
public interface DishMapper {

    @Select("select * from dish where id = #{id}")
    Dish getById(Long id);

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

    Integer countByMap(Map map);

}
