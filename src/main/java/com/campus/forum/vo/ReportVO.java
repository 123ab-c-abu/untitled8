package com.campus.forum.vo;

import com.campus.forum.entity.Report;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ReportVO extends Report {
    private String reporterNickname;
    private String targetTitle;
}