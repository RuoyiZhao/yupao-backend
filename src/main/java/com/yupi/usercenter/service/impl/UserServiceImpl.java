package com.yupi.usercenter.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.yupi.usercenter.common.ErrorCode;
import com.yupi.usercenter.constant.UserConstant;
import com.yupi.usercenter.exception.BusinessException;
import com.yupi.usercenter.model.domain.User;
import com.yupi.usercenter.model.domain.vo.UserVO;
import com.yupi.usercenter.service.UserService;
import com.yupi.usercenter.mapper.UserMapper;
import com.yupi.usercenter.utils.AlgorithmUtils;
import javafx.util.Pair;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.yupi.usercenter.constant.UserConstant.ADMIN_ROLE;
import static com.yupi.usercenter.constant.UserConstant.USER_LOGIN_STATE;

/**
* @author royzhao
* @description 针对表【user(用户)】的数据库操作Service实现
* @createDate 2025-07-11 11:28:55
*/
@Service
@Slf4j
public class UserServiceImpl extends ServiceImpl<UserMapper, User>
    implements UserService{

    //private final UserMapper userMapper;

//    public UserServiceImpl(UserMapper userMapper) {
//        this.userMapper = userMapper;
//    }

    @Resource
    private UserMapper userMapper;

    /*
    盐值 混淆密码
     */
    public static final String SALT = "yupi";

    /*
    用户登录态键
     */
    private static final String USER_LOGIN_STATE = "userLoginState";

    @Override
    public long userRegister(String userAccount, String userPassword, String checkPassword, String planetcode) {

        //1.校验
        if(StringUtils.isAnyBlank(userAccount, userPassword, checkPassword, planetcode)){
            //return -1;
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"参数为空");
        }

        if(userAccount.length() < 4){
            //return -1;
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户账号过短");
        }


        if (userAccount.contains(" ")) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "账号不能包含空格");
        }


        if(userPassword.length() < 8 || checkPassword.length() < 8){
            //return -1;
            throw new BusinessException(ErrorCode.PARAMS_ERROR,"用户密码过短");
        }

        if(planetcode.length() > 5)
        {
            //return -1;
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "星球编号过长");
        }


        //账户不能包含特殊字符
        String validateRegExp ="[`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]";;
        Matcher matcher = Pattern.compile(validateRegExp).matcher(userAccount);
        if(matcher.find()){
            return -1;
        }

        //密码和校验密码相同
        if(!userPassword.equals(checkPassword)){
            //return -1;
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "两次输入密码不一样");
        };


        //账户不能重复
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount",userAccount);
        Long count = userMapper.selectCount(queryWrapper);
        if(count > 0){
            //return -1;
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "用户账号重复");
        }

        //星球编号不能重复
        queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("planetCode",planetcode);
        count = userMapper.selectCount(queryWrapper);
        if(count > 0){
            //return -1;
            throw new BusinessException(ErrorCode.PARAMS_ERROR, "星球编号重复");
        }




        // 2.加密

        //final String SALT = "yupi";
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());


        // 3.插入数据

        User user = new User();
        user.setUserAccount(userAccount);
        user.setUserPassword(encryptPassword);
        user.setPlanetCode(planetcode);
        boolean saveResult = this.save(user);
        if(!saveResult){
            return -1;
        }

        return user.getId();
    }

    @Override
    public User userLogin(String userAccount, String userPassword, HttpServletRequest request) {

        //1.校验
        if(StringUtils.isAnyBlank(userAccount, userPassword)){
            return null;
        }

        if(userAccount.length() < 4){
            return null;
        }

        if(userPassword.length() < 8){
            return null;
        }


        //账户不能包含特殊字符
        String validateRegExp ="[`~!@#$%^&*()+=|{}':;',\\[\\].<>/?~！@#￥%……&*（）——+|{}【】‘；：”“’。，、？]";;
        Matcher matcher = Pattern.compile(validateRegExp).matcher(userAccount);
        if(matcher.find()){
            return null;
        }

        // 2.加密
        String encryptPassword = DigestUtils.md5DigestAsHex((SALT + userPassword).getBytes());


        //查询用户是否存在
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("userAccount",userAccount);
        queryWrapper.eq("userPassword",encryptPassword);
        User user = userMapper.selectOne(queryWrapper);

        //用户不存在
        if(user == null){
            log.info("user login failed, userAccount cannot match userPassword");
            return null;
        }


        //3. 用户脱敏
        User safetyUser = getSafetyUser(user);

        //4. 记录用户的登录态
        request.getSession().setAttribute(USER_LOGIN_STATE,user);


        return safetyUser;
    }

    @Override
    public User getSafetyUser(User originUser){

        if(originUser == null){
            return null;
        }

        User safetyUser = new User();
        safetyUser.setId(originUser.getId());
        safetyUser.setUsername(originUser.getUsername());
        safetyUser.setUserAccount(originUser.getUserAccount());
        safetyUser.setAvatarUrl(originUser.getAvatarUrl());
        safetyUser.setGender(originUser.getGender());
        safetyUser.setEmail(originUser.getEmail());
        safetyUser.setPhone(originUser.getPhone());
        safetyUser.setUserStatus(originUser.getUserStatus());

        safetyUser.setUserRole(originUser.getUserRole());

        safetyUser.setPlanetCode(originUser.getPlanetCode());

        safetyUser.setTags(originUser.getTags());

        safetyUser.setCreateTime(originUser.getCreateTime());
        return safetyUser;
    }


    /**
     * 用户注销
     * @param request
     */
    @Override
    public int userLogout(HttpServletRequest request) {
        //移除登录态
        request.getSession().removeAttribute(USER_LOGIN_STATE);
        return 1;

    }


    /**
     * 根据标签搜索用户 (根据内存查询）
     * @param tagNameList
     * @return
     */
    @Override
    public List<User> searchUsersByTags(List<String> tagNameList) {

        System.out.println("开始搜索用户，标签列表: " + tagNameList);
        if (CollectionUtils.isEmpty(tagNameList)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        // 1.先查询所有用户
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        List<User> userList = userMapper.selectList(queryWrapper);
        // 解析json字符串，将json转为user对象
        Gson gson = new Gson();

        // 2.在内存中判断是否包含要求的标签
        List<User> resultUserList = userList.stream().filter(user -> {
            String tagStr = user.getTags();

            // 如果取出的字段已经为空，直接返回false
            if(StringUtils.isBlank(tagStr)) {
                return false;
            }

            Set<String> tempTagNameSet = gson.fromJson(tagStr, new TypeToken<Set<String>>(){}.getType());


            tempTagNameSet = Optional.ofNullable(tempTagNameSet).orElse(new HashSet<>());

            for (String tagName : tagNameList) {
                if(!tempTagNameSet.contains(tagName)){
                    return false;
                }
            }
            return true;
        }).map(this::getSafetyUser).collect(Collectors.toList());

        System.out.println("查到的用户列表：" + resultUserList);

        return resultUserList;

    }

    @Override
    public int updateUser(User user, User loginUser) {
        long userId = user.getId();
        if(userId <= 0) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        // todo：补充校验，如果用户没有传任何要更新的值，就直接报错，不用执行更新语句

        //如果是管理员，允许任意更新用户
        //如果不是管理员，只允许更新自己的信息
        if(!isAdmin(loginUser) && userId != loginUser.getId()) {
            throw new BusinessException(ErrorCode.NO_AUTH);

        }
        User oldUser = userMapper.selectById(userId);
        if(oldUser == null) {
            throw new BusinessException(ErrorCode.NO_AUTH);
        }
        return userMapper.updateById(user);
    }

    @Override
    public User getLoginUser(HttpServletRequest request) {
        if(request == null) {
            return null;
        }
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);

        if(userObj == null) {
            throw new BusinessException(ErrorCode.NO_AUTH);
        }

        return (User)userObj;
    }

    /**
     * 是否为管理员
     * @param request
     * @return
     */
    public boolean isAdmin(HttpServletRequest request) {
        //仅管理员可查询
        Object userObj = request.getSession().getAttribute(USER_LOGIN_STATE);
        User user = (User) userObj;
        if (user == null || user.getUserRole() != ADMIN_ROLE) {
            return false;
        }
        return true;
    }


    /**
     * 是否为管理员
     * @param loginUser
     * @return
     */
    public boolean isAdmin(User loginUser) {
        return loginUser != null && loginUser.getUserRole() == ADMIN_ROLE;
    }

    /**
     * 匹配用户
     * @param num
     * @param loginUser
     * @return
     */
    @Override
    public List<User> matchUsers(long num, User loginUser) {
        QueryWrapper<User> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("id", "tags");
        queryWrapper.isNotNull("tags");
        List<User> userList = this.list(queryWrapper);
        String tags = loginUser.getTags();
        Gson gson = new Gson();
        List<String> tagList = gson.fromJson(tags, new TypeToken<List<String>>(){}.getType());

        //用户列表的下表 => 相似度
        List<Pair<User, Long>> list = new ArrayList<>();
        //SortedMap<Integer, Long> indexDistanceMap = new TreeMap<>();

        //依次计算所有用户和当前用户的相似度
        for(int i = 0; i < userList.size(); i++){
            User user = userList.get(i);
            String userTags = user.getTags();
            // 用户无标签或者为当前自己
            if(StringUtils.isBlank(userTags) || user.getId() ==  loginUser.getId() ){
                continue;
            }
            List<String> userTagList = gson.fromJson(userTags, new TypeToken<List<String>>(){}.getType());
            //计算分数
            long distance = AlgorithmUtils.minDistance(tagList, userTagList);
            //indexDistanceMap.put(i, distance);
            list.add(new Pair<>(user, distance));
        }
        //按编辑距离由小到大排序
        List<Pair<User, Long>> topUserPairList = list.stream()
                .sorted((a, b) ->(int)(a.getValue() - b.getValue()))
                .limit(num)
                .collect(Collectors.toList());
        //原本顺序的 userId列表
        List<Long> userIdList = topUserPairList.stream()
                .map(pair -> pair.getKey().getId()).collect(Collectors.toList());
        QueryWrapper<User> userQueryWrapper = new QueryWrapper<>();
        userQueryWrapper.in("id", userIdList);
        //1, 3, 2
        //User1, User2, User3
        //1-User1, 2-User2, 3-User3
        Map<Long, List<User>> userIdUserListMap = this.list(userQueryWrapper)
                .stream()
                .map(user -> getSafetyUser(user))
                .collect(Collectors.groupingBy(User::getId));

        List<User> finalUserList = new ArrayList<>();
        for(Long userId : userIdList) {
            finalUserList.add(userIdUserListMap.get(userId).get(0));
        }
        return finalUserList;

    }

    /**
     * 根据标签搜索用户 (SQL查询）
     * @param tagNameList
     * @return
     */
    @Deprecated
    private List<User> searchUsersByTagsBySQL(List<String> tagNameList) {

        if (CollectionUtils.isEmpty(tagNameList)) {
            throw new BusinessException(ErrorCode.PARAMS_ERROR);
        }

        QueryWrapper <User> queryWrapper = new QueryWrapper<>();
        //拼接 and 查询

        for(String  tagName : tagNameList){
            queryWrapper = queryWrapper.like("tags", tagName);
        }

        List<User> userList = userMapper.selectList(queryWrapper);
        return userList.stream().map(this::getSafetyUser).collect(Collectors.toList());


    }


}




