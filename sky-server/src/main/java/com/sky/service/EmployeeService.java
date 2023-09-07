package com.sky.service;

import com.sky.dto.EmployeeDTO;
import com.sky.dto.EmployeeLoginDTO;
import com.sky.dto.EmployeePageQueryDTO;
import com.sky.dto.PasswordEditDTO;
import com.sky.entity.Employee;
import com.sky.result.PageResult;

public interface EmployeeService {

    /**
     * 员工登录
     *
     * @param employeeLoginDTO
     * @return
     */
    Employee login(EmployeeLoginDTO employeeLoginDTO);

    /*
    新增员工
     */

    void save(EmployeeDTO employeeDTO);

    /*
    分页查询
     */

    PageResult pageQuery(EmployeePageQueryDTO employeePageQueryDTO);
    /*
    禁用账号
     */

    void startOrStop(Integer status, Long id);

    /*
    查询更新数据
     */
    EmployeeDTO selectEmployeeId(Long id);

    void updateEmployee(EmployeeDTO employeeDTO);


    void updateEmployeePass(PasswordEditDTO passwordEditDTO);
}
