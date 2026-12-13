package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.entity.Report;
import com.campus.forum.mapper.ReportMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    public record ReportRequest(@NotBlank String targetType,
                                @NotNull Long targetId,
                                @NotBlank(message = "请填写举报理由") @Size(max = 500) String reason) {
    }

    private final ReportMapper reportMapper;

    public ReportController(ReportMapper reportMapper) {
        this.reportMapper = reportMapper;
    }

    @PostMapping
    public Result<Void> submit(@Valid @RequestBody ReportRequest request,
                               @RequestAttribute Long userId) {
        Report report = new Report();
        report.setReporterId(userId);
        report.setTargetType(request.targetType());
        report.setTargetId(request.targetId());
        report.setReason(request.reason());
        report.setStatus(0);
        reportMapper.insert(report);
        return Result.success();
    }
}