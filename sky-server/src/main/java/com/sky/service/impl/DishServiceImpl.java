package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.DishDTO;
import com.sky.dto.DishPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.DishFlavor;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.exception.DishStopFailedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishFlavorMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealDishMapper;
import com.sky.result.PageResult;
import com.sky.service.DishService;
import com.sky.vo.DishVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @date: 2023/2/23 13:58
 * @author: linying
 */
@Service
public class DishServiceImpl implements DishService {

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DishFlavorMapper dishFlavorMapper;

    @Autowired
    private SetMealDishMapper setMealDishMapper;


    @Override
    public PageResult page(DishPageQueryDTO dishPageQueryDTO) {
        // 菜品表分页查询
        PageHelper.startPage(dishPageQueryDTO.getPage(), dishPageQueryDTO.getPageSize());
        Page<DishVO> page = (Page<DishVO>) dishMapper.page(dishPageQueryDTO);

        // =========方法1 通过for循环根据每个分类id获取分类对象 知识点：for循环=======
        // 缺点：频繁连接数据库查询，消耗数据库连接资源较多（时间）（连接数）
        // List<DishVO> result = page.getResult();
        // for (DishVO dishVO : result) {
        //     // 根据每个分类id获取分类对象
        //     Category category = categoryMapper.findById(dishVO.getCategoryId());
        //     if (category != null) {
        //         dishVO.setCategoryName(category.getName());
        //     }
        // }

        // ========方法2：通过联表的方式查询 知识点：sql内连接========
        // 缺点：当联表的两张表特别大的时候，笛卡尔积结果非常庞大， m*n 消耗性能

        // ========方法3：推荐 单表查询，但是查询分类时一次性查出，在java代码中处理========
        // 知识点：list和set的区别 stream流的运用
        // 优点：查询数据库次数少，在内存中处理数据快
        // 获取查询到的菜品信息
        List<DishVO> result = page.getResult();
        // 获取菜品信息中所有的分类id 方法1
        // Set<Long> categoryIds = new HashSet<>();
        // for (DishVO dishVO : result) {
        //     categoryIds.add(dishVO.getCategoryId());
        // }
        // 获取菜品信息中所有的分类id 方法2
        List<Long> categoryIdList = result.stream().map(DishVO::getCategoryId).collect(Collectors.toList());
        Set<Long> categoryIds = new HashSet<>(categoryIdList);
        // 通过多个分类id查询相应的分类信息
        List<Category> categoryList = categoryMapper.findByIds(categoryIds);
        // 获取分类id对应的分类名称
        Map<Long, String> categoryMap = categoryList.stream().collect(Collectors.toMap(Category::getId, Category::getName));


        // for (DishVO dishVO : result) {
        //     String categoryName = categoryMap.get(dishVO.getCategoryId());
        //     dishVO.setCategoryName(categoryName);
        // }
        result.stream().forEach(dishVO -> {
            String categoryName = categoryMap.get(dishVO.getCategoryId());
            dishVO.setCategoryName(categoryName);
        });

        return new PageResult(page.getTotal(), page.getResult());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(DishDTO dishDTO) {
        // 1. 添加菜品信息
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);
        dishMapper.insert(dish);
        // 利用mybatis主键返回的功能返回添加的菜品id

        // 2. 添加口味信息
        // 2.1从dto中拿取出口味信息
        List<DishFlavor> flavors = dishDTO.getFlavors();
        if (!flavors.isEmpty()) {
            // 方法1 for循环一条一条口味插入数据库
            // 缺点：for循环调用数据库，消耗资源
            // for (DishFlavor flavor : flavors) {
            //     flavor.setDishId(dish.getId());
            //     dishFlavorMapper.insert(flavor);
            // }
            // 方法2 批量插入 知识点：sql语句批量插入 mybatis动态sql<foreach> stream流
            flavors.stream().forEach(flavor -> {
                flavor.setDishId(dish.getId());
            });
            dishFlavorMapper.batchInsert(flavors);
        }
    }

    @Override
    @Transactional
    public void delete(List<Long> dishIds) {
        System.out.println("参数......................." + dishIds);

        // 判断当前菜品是否可以删除
        //1. 菜品是否在起售中 查询这些菜品是否有起售中的
        // 根据删除的id和起售状态查询起售菜品的数量
        Long enableDish = dishMapper.countByIdsAndStatus(dishIds, StatusConstant.ENABLE);
        if (enableDish > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_ON_SALE);
        }
        // 2. 菜品是否被套餐关联
        Integer count = setMealDishMapper.countByDishIds(dishIds);
        // 当前有菜品出现在套餐菜品关系表中，即菜品与套餐有关联关系，不能删除
        if (count > 0) {
            throw new DeletionNotAllowedException(MessageConstant.DISH_BE_RELATED_BY_SETMEAL);
        }
        // 删除菜品
        dishMapper.delete(dishIds);
        // 删除口味
        dishFlavorMapper.delete(dishIds);
    }

    @Override
    public DishVO getById(Long id) {
        // 菜品表中获取菜品信息
        Dish dish = dishMapper.findById(id);

        // 口味表中获取口味信息
        List<DishFlavor> dishFlavors = dishFlavorMapper.findByDishId(id);

        // 把菜品信息和口味信息封装到菜品vo当中
        DishVO dishVO = new DishVO();

        BeanUtils.copyProperties(dish, dishVO);
        dishVO.setFlavors(dishFlavors);

        return dishVO;
    }

    @Override
    @Transactional
    public void edit(DishDTO dishDTO) {
        // 修改菜品表信息
        Dish dish = new Dish();
        BeanUtils.copyProperties(dishDTO, dish);

        dishMapper.update(dish);

        // 删除旧的口味
        List<Long> dishIds = new ArrayList<>();
        dishIds.add(dish.getId());
        dishFlavorMapper.delete(dishIds);

        // 添加新的口味
        List<DishFlavor> flavors = dishDTO.getFlavors();
        flavors.stream().forEach(flavor -> {
            flavor.setDishId(dish.getId());
        });
        dishFlavorMapper.batchInsert(flavors);

    }

    @Override
    public List<DishVO> getByCategory(Long categoryId) {
        List<DishVO> dishVOList = dishMapper.findByCategoryId(categoryId);

        List<Long> dishIds = dishVOList.stream().map(DishVO::getId).collect(Collectors.toList());
        // 通过多个菜品id查询这些菜品口味信息
        List<DishFlavor> dishFlavorList = dishFlavorMapper.findByDishIds(dishIds);
        //根据菜品id进行分组
        Map<Long, List<DishFlavor>> categoryMap = dishFlavorList.stream().collect(Collectors.groupingBy(DishFlavor::getDishId));

        for (DishVO dishVO : dishVOList) {
            List<DishFlavor> dishFlavors = categoryMap.get(dishVO.getId());
            dishVO.setFlavors(dishFlavors);
        }
        return dishVOList;
    }

    /**
     * 菜品的起售停售
     *
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        System.out.println("status.........................." + status);
        System.out.println("id.........................." + id);

        //被套餐关联的菜品不能被停售---通过菜品id查setmeal_dish表
        SetmealDish setmealDish = setMealDishMapper.getSetmealDishByDishId(id);

        if (setmealDish != null) {
            //菜品被套餐关联，不能被停售
            throw new DishStopFailedException(MessageConstant.DISH_BE_STOPED_BY_SETMEAL);
        }

        Dish dish = Dish.builder()
                .id(id)
                .status(status)
                .build();

        dishMapper.update(dish);
    }
}

