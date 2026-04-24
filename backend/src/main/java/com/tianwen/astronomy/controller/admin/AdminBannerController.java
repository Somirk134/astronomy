package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.Banner;
import com.tianwen.astronomy.mapper.BannerMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/api/admin/banners")
@RequiredArgsConstructor
public class AdminBannerController {

    private final BannerMapper bannerMapper;

    @GetMapping
    public ApiResponse<List<Banner>> list(@RequestParam(defaultValue = "HOME") String positionCode) {
        return ApiResponse.ok(bannerMapper.selectList(new LambdaQueryWrapper<Banner>()
                .eq(Banner::getPositionCode, positionCode)
                .orderByAsc(Banner::getSortOrder)
                .orderByDesc(Banner::getCreatedAt)));
    }

    @PostMapping
    public ApiResponse<Banner> create(@RequestBody Banner banner) {
        banner.setId(null);
        banner.setPositionCode(banner.getPositionCode() == null ? "HOME" : banner.getPositionCode());
        banner.setStatus(banner.getStatus() == null ? AppConstants.STATUS_ENABLED : banner.getStatus());
        banner.setSortOrder(banner.getSortOrder() == null ? 0 : banner.getSortOrder());
        bannerMapper.insert(banner);
        return ApiResponse.ok(banner);
    }

    @PutMapping("/{id}")
    public ApiResponse<Banner> update(@PathVariable Long id, @RequestBody Banner banner) {
        if (bannerMapper.selectById(id) == null) {
            throw new BusinessException("Banner not found");
        }
        banner.setId(id);
        bannerMapper.updateById(banner);
        return ApiResponse.ok(bannerMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        bannerMapper.deleteById(id);
        return ApiResponse.ok();
    }
}

