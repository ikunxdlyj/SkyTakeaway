package com.sky.service.impl;

import com.sky.mapper.TestBookMapper;
import com.sky.service.TestBookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author Mtz
 * @version 1.0
 * @2023/10/2010:14
 * @function
 * @comment
 */
@Service
public class TestBookServiceImpl implements TestBookService {


    @Autowired
    private TestBookMapper testBookMapper;

    @Override
    public void delete(int id) {
        testBookMapper.delete(id);
    }
}
