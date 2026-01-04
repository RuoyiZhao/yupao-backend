package com.yupi.usercenter.service;

import com.yupi.usercenter.exception.BusinessException;
import com.yupi.usercenter.model.domain.User;
import org.junit.Assert;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 用户服务测试
 */
@SpringBootTest
class UserServiceTest {


    @Resource
    private UserService userService;

    @Test
    public void testAddUser() {
        User user = new User();
        user.setUsername("dogYupi");
        user.setUserAccount("123");
        user.setAvatarUrl("");
        user.setGender(0);
        user.setUserPassword("xxx");
        user.setPhone("123");
        user.setEmail("456");

        boolean result = userService.save(user);
        System.out.println(user.getId());
        Assertions.assertTrue(result);
    }

    /*
    @Test
    void userRegister() {

        String userAccount = "yupi";
        String userPassword = "";
        String checkPassword = "123456";
        String planetCode = "1";
        long result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        //Assertions.assertEquals(-1,result);

        userAccount = "yu";
        result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,result);

        userAccount = "yupi";
        userPassword = "123456";
        result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,result);

        userAccount = "yu pi";
        userPassword = "12345678";
        result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,result);

        checkPassword = "123456789";
        result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,result);

        userAccount = "dogyupi";
        checkPassword = "12345678";
        result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertEquals(-1,result);

        userAccount = "yupi";
        result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
        Assertions.assertTrue(result > 0);


    }
    */

    @Test
    void userRegister() {
        String planetCode = "10";

        // 1. 账号为空或密码为空等非法情况，应该断言抛异常
        Assertions.assertThrows(BusinessException.class, () -> {
            userService.userRegister("yupi", "", "123456", planetCode);
        });

        Assertions.assertThrows(BusinessException.class, () -> {
            userService.userRegister("yu", "12345678", "12345678", planetCode);
        });

        Assertions.assertThrows(BusinessException.class, () -> {
            userService.userRegister("yu pi", "12345678", "12345678", planetCode);
        });

        Assertions.assertThrows(BusinessException.class, () -> {
            userService.userRegister("yupi", "12345678", "87654321", planetCode);
        });

        // 2. 正常注册（唯一的一个合法用例）
        String userAccount = "dogyupi2025"; // 保证是新的用户名
        String userPassword = "12345678";
        String checkPassword = "12345678";

//        long result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
//        Assertions.assertTrue(result > 0);

        try {
            long result = userService.userRegister(userAccount, userPassword, checkPassword, planetCode);
            Assertions.assertTrue(result > 0);
        } catch (BusinessException e) {
            e.printStackTrace();
            Assertions.fail("注册时抛出 BusinessException，message=" + e.getMessage());
        }
    }

    @Test
    public void testSearchUsersByTags() {
        List<String>  tagNameList = Arrays.asList("python", "大四","女", "编程");
        List<User> userList = userService.searchUsersByTags(tagNameList);
        Assert.assertNotNull(userList);
    }

}