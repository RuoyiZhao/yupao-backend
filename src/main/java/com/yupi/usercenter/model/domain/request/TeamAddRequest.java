package com.yupi.usercenter.model.domain.request;


import lombok.Data;

import java.io.Serializable;
import java.util.Date;

@Data
public class TeamAddRequest implements Serializable {


    private static final long serialVersionUID = 1L;

    /**
     * 队伍名称
     */
    private String name;

    /**
     * 描述
     */
    private String description;

    /**
     * 最大人数
     */
    private Integer maxNum;

    /**
     * 过期时间
     */
    private Date expireTime;

    /**
     * 用户Id（队长用户ID）
     */
    private Long userId;

    /**
     * 队伍状态（0-公开，1-私有，2-加密）
     */
    private Integer status;

    /**
     * 密码（加密队伍需要）
     */
    private String password;

}
