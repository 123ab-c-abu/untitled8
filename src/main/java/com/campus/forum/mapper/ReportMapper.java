package com.campus.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.entity.Report;
import com.campus.forum.vo.ReportVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface ReportMapper extends BaseMapper<Report> {

    @Select("SELECT r.*, u.nickname AS reporter_nickname "
            + "FROM forum_report r LEFT JOIN sys_user u ON r.reporter_id = u.id "
            + "ORDER BY r.status ASC, r.created_at DESC")
    IPage<ReportVO> selectReportPage(Page<ReportVO> page);
}