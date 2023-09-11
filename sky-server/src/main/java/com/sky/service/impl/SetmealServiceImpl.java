package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Category;
import com.sky.entity.Dish;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.exception.SetmealEnableFailedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetMealDishMapper;
import com.sky.mapper.SetMealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.SetmealVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 套餐业务实现
 */
@Service
@Slf4j
public class SetmealServiceImpl implements SetmealService {

    @Autowired
    private SetMealMapper setMealMapper;
    @Autowired
    private SetMealDishMapper setMealDishMapper;
    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;


    /**
     * 新增套餐，同时需要保存套餐和菜品的关联关系
     *
     * @param setmealDTO
     */
    @Transactional
    public void saveWithDish(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);

        //向套餐表插入数据
        setMealMapper.insert(setmeal);

        //获取生成的套餐id
        Long setmealId = setmeal.getId();

        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        setmealDishes.forEach(setmealDish -> {
            setmealDish.setSetmealId(setmealId);
        });

        //保存套餐和菜品的关联关系
        setMealDishMapper.insertBatch(setmealDishes);
    }

    /**
     * 分页查询
     *
     * @param setmealPageQueryDTO
     * @return
     */
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        int pageNum = setmealPageQueryDTO.getPage();
        int pageSize = setmealPageQueryDTO.getPageSize();

        PageHelper.startPage(pageNum, pageSize);
        Page<Setmeal> page = setMealMapper.pageQuery(setmealPageQueryDTO);
        List<Setmeal> setmealList = page.getResult();
        if (setmealList.isEmpty()) {
            return new PageResult(page.getTotal(), setmealList);
        }

        // 套餐分类名称
        // 获取查询套餐内所有的分类id
        List<Long> categoryIdList = setmealList.stream().map(Setmeal::getCategoryId).collect(Collectors.toList());
        // 去重
        Set<Long> categoryIds = new HashSet<>(categoryIdList);
        // 通过多个分类id查询相应的分类信息
        List<Category> categoryList = categoryMapper.findByIds(categoryIds);
        // 获取分类id对应的分类名称
        Map<Long, String> categoryMap = categoryList.stream().collect(Collectors.toMap(Category::getId, Category::getName));
        List<SetmealVO> list = new ArrayList<>();
        setmealList.stream().forEach(setmeal -> {
            SetmealVO vo = new SetmealVO();
            BeanUtils.copyProperties(setmeal, vo);
            String categoryName = categoryMap.get(setmeal.getCategoryId());
            vo.setCategoryName(categoryName);

            list.add(vo);
        });

        return new PageResult(page.getTotal(), list);
    }

    /**
     * 批量删除套餐
     *
     * @param ids
     */
    @Transactional(rollbackFor = Exception.class)
    public void deleteBatch(List<Long> ids) {
        // 查出所有套餐，判断套餐，起售中的套餐无法删除
        List<Setmeal> list = setMealMapper.findByIds(ids);
        // 循环判断每个套餐，起售中的套餐无法删除
        for (Setmeal setmeal : list) {
            if (StatusConstant.ENABLE == setmeal.getStatus()) {
                //起售中的套餐不能删除
                throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
            }
        }
        // 删除套餐
        setMealMapper.delete(ids);
        // 根据套餐id删除套餐和菜品的关系
        setMealDishMapper.deleteBySetmealIds(ids);

    }

    /**
     * 根据id查询套餐和套餐菜品关系
     *
     * @param id
     * @return
     */
    public SetmealVO getByIdWithDish(Long id) {
        // 查询套餐信息
        Setmeal setmeal = setMealMapper.findById(id);

        // 查询套餐菜品信息
        List<SetmealDish> setmealDishes = setMealDishMapper.findBySetMealId(setmeal.getId());

        // 封装数据
        SetmealVO setmealVO = new SetmealVO();
        BeanUtils.copyProperties(setmeal, setmealVO);
        setmealVO.setSetmealDishes(setmealDishes);
        return setmealVO;
    }

    /**
     * 修改套餐
     *
     * @param setmealDTO
     */
    @Transactional
    @CacheEvict(cacheNames = "setmeal_category", key = "#setmealDTO.categoryId")
    public void update(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO, setmeal);

        //1、修改套餐表，执行update
        setMealMapper.update(setmeal);

        //套餐id
        Long setmealId = setmealDTO.getId();

        //2、删除套餐和菜品的关联关系，操作setmeal_dish表，执行delete
        setMealDishMapper.deleteBySetmealId(setmealId);

        List<SetmealDish> setmealDishes = setmealDTO.getSetmealDishes();
        setmealDishes.forEach(setmealDish -> {
            setmealDish.setSetmealId(setmealId);
        });
        //3、重新插入套餐和菜品的关联关系，操作setmeal_dish表，执行insert
        setMealDishMapper.insertBatch(setmealDishes);

        // redisTemplate.delete(setmeal.getCategoryId().toString());
    }

    /**
     * 套餐起售、停售
     *
     * @param status
     * @param setMealId
     */
    public void startOrStop(Integer status, Long setMealId) {
        // 起售套餐时，判断套餐内是否有停售菜品，有停售菜品提示 "套餐内包含未启售菜品，无法启售"
        if (StatusConstant.ENABLE.equals(status)) {
            // 根据套餐id查询 套餐对应的菜品有哪些
            List<SetmealDish> setmealDishList = setMealDishMapper.findBySetMealId(setMealId);
            List<Long> dishIds = setmealDishList.stream().map(SetmealDish::getDishId).collect(Collectors.toList());
            List<Dish> list = dishMapper.findByIds(dishIds);
            for (Dish dish : list) {
                // 只要有菜品是停售状态的 套餐就不能起售
                if (StatusConstant.DISABLE.equals(dish.getStatus())) {
                    throw new SetmealEnableFailedException(MessageConstant.SETMEAL_ENABLE_FAILED);
                }
            }
        }
        // 更新套餐状态
        Setmeal setmeal = Setmeal.builder().id(setMealId).status(status).build();
        setMealMapper.update(setmeal);
    }

    @Override
    @Cacheable(cacheNames = "setmeal_category", key = "#categoryId")
    public List<SetmealVO> getByCategory(Long categoryId) {
        // Object o = redisTemplate.opsForValue().get(categoryId.toString());
        // if (o != null) {
        //     return (List<SetmealVO>) o;
        // }

        List<SetmealVO> list = setMealMapper.findByCategoryId(categoryId);

        // 把查询数据库的结果存入redis
        // redisTemplate.opsForValue().set(categoryId.toString(), list, 16, TimeUnit.HOURS);
        return list;
    }

    @Override
    public List<SetmealVO> getSetmealDishBySetmealId(Long id) {
        // 根据套餐id去套餐菜品关系表中获取套餐对应的菜品id；
        List<SetmealDish> setmealDishList = setMealDishMapper.findBySetMealId(id);
        // 获取套餐对应的菜品id
        List<Long> dishIds = new ArrayList<>();
        for (SetmealDish setmealDish : setmealDishList) {
            Long dishId = setmealDish.getDishId();
            dishIds.add(dishId);
        }
        // 根据菜品id的集合获取套餐对应的菜品信息
        List<Dish> dishList = dishMapper.findByIds(dishIds);
        // 把菜品信息列表转换成 map key是菜品id，value是菜品
        Map<Long, Dish> categoryMap = dishList.stream().collect(Collectors.toMap(Dish::getId, Function.identity()));

        // 封装返回结果的数据
        List<SetmealVO> list = new ArrayList<>();
        for (SetmealDish setmealDish : setmealDishList) {
            SetmealVO vo = new SetmealVO();
            BeanUtils.copyProperties(setmealDish, vo);
            Dish dish = categoryMap.get(setmealDish.getDishId());
            vo.setDescription(dish.getDescription());
            vo.setImage(dish.getImage());
            list.add(vo);
        }

        return list;
    }
}
