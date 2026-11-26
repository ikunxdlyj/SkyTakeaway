package com.sky.mapper;

import org.apache.ibatis.annotations.Mapper;

/**
 * @author Mtz
 * @version 1.0
 * @2023/10/2010:12
 * @function
 * @comment
 */
@Mapper
public interface TestBookMapper {

    void delete(int id);

}
