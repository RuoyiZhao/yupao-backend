package com.yupi.usercenter.model.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.yupi.usercenter.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Date;
import java.util.List;

@EqualsAndHashCode(callSuper = true)
@Data
public class TeamQuery  extends PageRequest {

    /**
     * id（主键）
     */
    private Long id;

    /**
     * 搜索关键词 （同时对队伍名称和描述搜索）
     */
    private String searchText;

    /**
     * id 列表
     */
    private List<Long> idList;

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
     * 用户Id（队长用户ID）
     */
    private Long userId;

    /**
     * 队伍状态（0-公开，1-私有，2-加密）
     */
    private Integer status;

}
