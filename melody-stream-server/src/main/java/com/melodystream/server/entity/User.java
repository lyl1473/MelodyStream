package com.melodystream.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data // Lombok：自动生成 Getter/Setter/ToString
@TableName("sys_user") // 对应数据库表名
public class User {

    @TableId(type = IdType.AUTO) // 主键自增
    private Long id;

    private String username;

    private String password;

    private String nickname;

    private String avatar;

    private String email;

    private String phone;

    private Integer gender;

    private String signature;

    // 自动填充策略：插入时自动填充当前时间
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    // 自动填充策略：更新时自动填充当前时间
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 逻辑删除字段：0表示未删除，1表示已删除
    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;
}