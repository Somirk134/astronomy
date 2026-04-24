package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.ObservationLog;
import com.tianwen.astronomy.mapper.ObservationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/observations")
@RequiredArgsConstructor
public class AdminObservationController {

    private final ObservationLogMapper observationLogMapper;

    @GetMapping
    public ApiResponse<PageResponse<ObservationLog>> list(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "10") long size
    ) {
        Page<ObservationLog> result = observationLogMapper.selectPage(new Page<>(page, size),
                new LambdaQueryWrapper<ObservationLog>()
                        .eq(StringUtils.hasText(status), ObservationLog::getStatus, status)
                        .like(StringUtils.hasText(keyword), ObservationLog::getTitle, keyword)
                        .orderByDesc(ObservationLog::getObservationTime));
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<ObservationLog> detail(@PathVariable Long id) {
        ObservationLog log = observationLogMapper.selectById(id);
        if (log == null) {
            throw new BusinessException("Observation log not found");
        }
        return ApiResponse.ok(log);
    }

    @PostMapping
    public ApiResponse<ObservationLog> create(@RequestBody ObservationLog log) {
        log.setId(null);
        log.setStatus(StringUtils.hasText(log.getStatus()) ? log.getStatus() : AppConstants.STATUS_PUBLISHED);
        observationLogMapper.insert(log);
        return ApiResponse.ok(log);
    }

    @PutMapping("/{id}")
    public ApiResponse<ObservationLog> update(@PathVariable Long id, @RequestBody ObservationLog log) {
        if (observationLogMapper.selectById(id) == null) {
            throw new BusinessException("Observation log not found");
        }
        log.setId(id);
        observationLogMapper.updateById(log);
        return ApiResponse.ok(observationLogMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        observationLogMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

