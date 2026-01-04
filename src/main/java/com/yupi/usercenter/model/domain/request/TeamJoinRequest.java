package com.yupi.usercenter.model.domain.request;

import lombok.Data;

import java.util.Date;

@Data
public class TeamJoinRequest {

    private static final long serialVersionUID = 1L;


    /**
     * 队伍id
     */
    private Long teamId;


    /**
     * 密码（加密队伍需要）
     */
    private String password;
}
