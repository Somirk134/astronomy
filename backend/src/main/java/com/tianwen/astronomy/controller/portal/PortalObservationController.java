package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.ObservationLog;
import com.tianwen.astronomy.mapper.ObservationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/observations")
@RequiredArgsConstructor
public class PortalObservationController {

    private final ObservationLogMapper observationLogMapper;

    @GetMapping
    public ApiResponse<PageResponse<ObservationLog>> list(
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<ObservationLog> result = observationLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<ObservationLog>()
                        .eq(ObservationLog::getStatus, AppConstants.STATUS_PUBLISHED)
                        .orderByDesc(ObservationLog::getObservationTime));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<ObservationLog> detail(@PathVariable Long id) {
        ObservationLog log = observationLogMapper.selectById(id);
        if (log == null || !AppConstants.STATUS_PUBLISHED.equals(log.getStatus())) {
            throw new BusinessException("Observation log not found");
        }
        return ApiResponse.ok(log);
    }
}

