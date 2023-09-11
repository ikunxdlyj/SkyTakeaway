package com.sky.service;

import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;

/**
 * @author Mtz
 * @version 1.0
 * @2023/9/1016:31
 * @function
 * @comment
 */
public interface UserService {
    /*
    微信登录
     */
    User wxLogin(UserLoginDTO userLoginDTO);
}
