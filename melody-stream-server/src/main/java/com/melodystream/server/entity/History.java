package com.melodystream.server.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("usr_history")
public class History {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String songId;

    private String songName;

    private String artist;

    private String cover;

    private Long duration;

    private LocalDateTime playedAt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic(value = "0", delval = "1")
    private Integer delFlag;
}
