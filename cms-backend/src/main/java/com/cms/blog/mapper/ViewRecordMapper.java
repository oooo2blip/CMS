package com.cms.blog.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cms.blog.entity.ViewRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

@Mapper
public interface ViewRecordMapper extends BaseMapper<ViewRecord> {

    int countByArticleIdAndIpAndDate(@Param("articleId") Long articleId,
                                       @Param("ip") String ip,
                                       @Param("viewDate") LocalDate viewDate);
}
