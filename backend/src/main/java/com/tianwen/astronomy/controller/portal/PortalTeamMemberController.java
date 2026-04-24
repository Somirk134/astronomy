package com.tianwen.astronomy.controller.portal;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.entity.TeamMember;
import com.tianwen.astronomy.mapper.TeamMemberMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/portal/team-members")
@RequiredArgsConstructor
public class PortalTeamMemberController {

    private final TeamMemberMapper teamMemberMapper;

    @GetMapping
    public ApiResponse<List<TeamMember>> list() {
        return ApiResponse.ok(teamMemberMapper.selectList(new LambdaQueryWrapper<TeamMember>()
                .eq(TeamMember::getStatus, AppConstants.STATUS_ENABLED)
                .orderByAsc(TeamMember::getSortOrder)
                .orderByDesc(TeamMember::getCreatedAt)));
    }
}
