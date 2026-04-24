package com.tianwen.astronomy.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.tianwen.astronomy.common.constant.AppConstants;
import com.tianwen.astronomy.common.exception.BusinessException;
import com.tianwen.astronomy.dto.LoginRequest;
import com.tianwen.astronomy.dto.LoginResponse;
import com.tianwen.astronomy.entity.AdminUser;
import com.tianwen.astronomy.mapper.AdminUserMapper;
import com.tianwen.astronomy.security.JwtUtil;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        AdminUser user = adminUserMapper.selectOne(new LambdaQueryWrapper<AdminUser>()
                .eq(AdminUser::getUsername, request.getUsername()));
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new BusinessException(401, "账号或密码错误");
        }
        if (!AppConstants.STATUS_ENABLED.equals(user.getStatus())) {
            throw new BusinessException(403, "管理员账号已停用");
        }
        user.setLastLoginAt(LocalDateTime.now());
        adminUserMapper.updateById(user);
        return new LoginResponse(
                jwtUtil.generate(user),
                user.getId(),
                user.getUsername(),
                user.getRealName(),
                user.getRoleCode()
        );
    }
}
