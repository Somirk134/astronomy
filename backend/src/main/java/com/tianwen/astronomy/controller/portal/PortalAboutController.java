package com.tianwen.astronomy.controller.portal;

import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.service.SiteConfigService;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/about")
@RequiredArgsConstructor
public class PortalAboutController {

    private final SiteConfigService siteConfigService;

    @GetMapping
    public ApiResponse<Map<String, Object>> getAbout() {
        return ApiResponse.ok(siteConfigService.getAboutConfig());
    }
}
