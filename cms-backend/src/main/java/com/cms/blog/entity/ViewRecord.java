package com.cms.blog.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("view_record")
public class ViewRecord implements Serializable {

    private Long id;

    private Long articleId;

    private String ip;

    private LocalDate viewDate;

    private LocalDateTime createdAt;
}
