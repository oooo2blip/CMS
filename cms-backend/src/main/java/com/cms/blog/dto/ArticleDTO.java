package com.cms.blog.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.List;

@Data
public class ArticleDTO {

    @NotBlank(message = "文章标题不能为空")
    private String title;

    private String summary;

    private String content;

    private String coverImage;

    private Long categoryId;

    private List<Long> tagIds;

    private Integer status;

    private Integer isTop;
}
