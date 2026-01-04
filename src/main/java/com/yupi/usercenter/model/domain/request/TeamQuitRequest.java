package com.yupi.usercenter.model.domain.request;

import lombok.Data;


/**
 * 用户退出队伍请求体
 */
@Data
public class TeamQuitRequest {

    private static final long serialVersionUID = 1L;


    /**
     * 队伍id
     */
    private Long teamId;

}

