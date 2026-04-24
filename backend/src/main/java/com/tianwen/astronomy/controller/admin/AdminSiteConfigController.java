package com.tianwen.astronomy.controller.admin;

import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.service.SiteConfigService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/site-config")
@RequiredArgsConstructor
public class AdminSiteConfigController {

    private final SiteConfigService siteConfigService;

    @GetMapping("/about")
    public ApiResponse<Map<String, Object>> getAbout() {
        return ApiResponse.ok(siteConfigService.getAboutConfig());
    }

    @PutMapping("/about")
    public ApiResponse<Map<String, Object>> updateAbout(@RequestBody Map<String, Object> payload) {
        return ApiResponse.ok(siteConfigService.saveAboutConfig(payload));
    }
}
