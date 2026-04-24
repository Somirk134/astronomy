package com.tianwen.astronomy.controller.admin;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.tianwen.astronomy.common.api.ApiResponse;
import com.tianwen.astronomy.common.api.PageResponse;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.entity.TeamMember;
import com.tianwen.astronomy.mapper.TeamMemberMapper;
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
@RequestMapping("/api/admin/team-members")
@RequiredArgsConstructor
public class AdminTeamMemberController {

    private final TeamMemberMapper teamMemberMapper;

    @GetMapping
    public ApiResponse<PageResponse<TeamMember>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") long page,
            @RequestParam(defaultValue = "12") long size
    ) {
        LambdaQueryWrapper<TeamMember> wrapper = new LambdaQueryWrapper<TeamMember>()
                .eq(StringUtils.hasText(status), TeamMember::getStatus, status)
                .and(StringUtils.hasText(keyword), query -> query
                        .like(TeamMember::getName, keyword)
                        .or()
                        .like(TeamMember::getPositionTitle, keyword)
                        .or()
                        .like(TeamMember::getDepartmentName, keyword))
                .orderByAsc(TeamMember::getSortOrder)
                .orderByDesc(TeamMember::getCreatedAt);
        Page<TeamMember> result = teamMemberMapper.selectPage(new Page<>(page, size), wrapper);
        return ApiResponse.ok(PageResponse.from(result));
    }

    @GetMapping("/{id}")
    public ApiResponse<TeamMember> detail(@PathVariable Long id) {
        TeamMember member = teamMemberMapper.selectById(id);
        if (member == null) {
            throw new BusinessException("Team member not found");
        }
        return ApiResponse.ok(member);
    }

    @PostMapping
    public ApiResponse<TeamMember> create(@RequestBody TeamMember member) {
        member.setId(null);
        member.setStatus(StringUtils.hasText(member.getStatus()) ? member.getStatus() : AppConstants.STATUS_ENABLED);
        member.setSortOrder(member.getSortOrder() == null ? 0 : member.getSortOrder());
        teamMemberMapper.insert(member);
        return ApiResponse.ok(member);
    }

    @PutMapping("/{id}")
    public ApiResponse<TeamMember> update(@PathVariable Long id, @RequestBody TeamMember member) {
        if (teamMemberMapper.selectById(id) == null) {
            throw new BusinessException("Team member not found");
        }
        member.setId(id);
        teamMemberMapper.updateById(member);
        return ApiResponse.ok(teamMemberMapper.selectById(id));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        teamMemberMapper.deleteById(id);
        return ApiResponse.ok();
    }
}
