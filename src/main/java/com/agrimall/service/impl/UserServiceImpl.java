package com.agrimall.service.impl;

import com.agrimall.dto.LoginRequest;
import com.agrimall.dto.RegisterRequest;
import com.agrimall.dto.UserUpdateProfileDTO;
import com.agrimall.entity.User;
import com.agrimall.enums.ResultCode;
import com.agrimall.exception.BusinessException;
import com.agrimall.mapper.UserMapper;
import com.agrimall.service.UserService;
import com.agrimall.util.MediaUrlUtils;
import com.agrimall.utils.JwtUtils;
import com.agrimall.vo.LoginVO;
import com.agrimall.vo.UserVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Override
    public LoginVO login(LoginRequest req) {
        String username = req.getUsername().trim();
        User user = baseMapper.selectByUsername(username);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException(ResultCode.FORBIDDEN, "账号已禁用");
        }
        try {
            if (user.getPassword() == null || !passwordEncoder.matches(req.getPassword(), user.getPassword())) {
                throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
            }
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(ResultCode.UNAUTHORIZED, "用户名或密码错误");
        }
        String roleJwt = jwtRole(user);
        String token = jwtUtils.generateToken(user);
        LoginVO vo = new LoginVO();
        vo.setToken(token);
        vo.setRole(roleJwt);
        vo.setUser(toUserVO(user));
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterRequest req) {
        String username = req.getUsername().trim();
        if (baseMapper.selectByUsername(username) != null) {
            throw new BusinessException(ResultCode.CONFLICT, "用户名已存在");
        }
        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setNickname(StringUtils.hasText(req.getNickname()) ? req.getNickname().trim() : username);
        if (StringUtils.hasText(req.getPhone())) {
            String p = req.getPhone().trim();
            if (!p.matches("^1[3-9]\\d{9}$")) {
                throw new BusinessException(ResultCode.BAD_REQUEST, "手机号格式不正确");
            }
            user.setPhone(p);
        }
        user.setRole(0);
        user.setStatus(1);
        if (!save(user)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "注册失败");
        }
    }

    @Override
    public UserVO getUserInfo(Long userId) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        return toUserVO(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateProfile(Long userId, UserUpdateProfileDTO dto) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (StringUtils.hasText(dto.getNickname())) {
            user.setNickname(dto.getNickname().trim());
        }
        if (dto.getAvatar() != null) {
            String av = dto.getAvatar().trim();
            Long aid = MediaUrlUtils.tryParseAssetId(av);
            if (aid != null) {
                user.setAvatarAssetId(aid);
                user.setAvatar(MediaUrlUtils.publicAssetUrl(aid));
            } else {
                user.setAvatar(av.isEmpty() ? null : av);
                user.setAvatarAssetId(null);
            }
        }
        if (dto.getPhone() != null) {
            user.setPhone(dto.getPhone().trim());
        }
        if (dto.getEmail() != null) {
            user.setEmail(dto.getEmail().trim());
        }
        if (!updateById(user)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "更新失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createUser(User user) {
        if (!StringUtils.hasText(user.getUsername())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "用户名不能为空");
        }
        if (baseMapper.selectByUsername(user.getUsername().trim()) != null) {
            throw new BusinessException(ResultCode.CONFLICT, "用户名已存在");
        }
        user.setUsername(user.getUsername().trim());
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword()));
        } else {
            throw new BusinessException(ResultCode.BAD_REQUEST, "密码不能为空");
        }
        if (user.getRole() == null) {
            user.setRole(0);
        }
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        return save(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(User user) {
        if (user.getId() == null) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "id不能为空");
        }
        User existing = getById(user.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        if (StringUtils.hasText(user.getPassword())) {
            user.setPassword(passwordEncoder.encode(user.getPassword().trim()));
        } else {
            user.setPassword(existing.getPassword());
        }
        return updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long id) {
        return removeById(id);
    }

    @Override
    public User getUserEntity(Long id) {
        return getById(id);
    }

    @Override
    public IPage<User> pageUsers(Page<User> page, String keyword) {
        LambdaQueryWrapper<User> q = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            q.and(w -> w.like(User::getUsername, kw).or().like(User::getNickname, kw));
        }
        q.orderByDesc(User::getCreateTime);
        return page(page, q);
    }

    @Override
    public IPage<UserVO> pageUserVOs(long current, long size, String keyword) {
        Page<User> p = new Page<>(current, size);
        IPage<User> raw = pageUsers(p, keyword);
        Page<UserVO> voPage = new Page<>(raw.getCurrent(), raw.getSize(), raw.getTotal());
        voPage.setRecords(raw.getRecords().stream().map(UserServiceImpl::toUserVO).collect(Collectors.toList()));
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setStatus(status);
        if (!updateById(user)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "更新失败");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminResetPassword(Long userId, String rawPassword) {
        if (!StringUtils.hasText(rawPassword) || rawPassword.length() < 6) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "新密码至少 6 位");
        }
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }
        user.setPassword(passwordEncoder.encode(rawPassword));
        if (!updateById(user)) {
            throw new BusinessException(ResultCode.SERVER_ERROR, "重置失败");
        }
    }

    private static String jwtRole(User user) {
        return user.getRole() != null && user.getRole() == 1 ? "admin" : "user";
    }

    private static UserVO toUserVO(User u) {
        String avatarOut = u.getAvatar();
        if (u.getAvatarAssetId() != null) {
            avatarOut = MediaUrlUtils.publicAssetUrl(u.getAvatarAssetId());
        }
        return UserVO.builder()
                .id(u.getId())
                .username(u.getUsername())
                .nickname(u.getNickname())
                .avatar(avatarOut)
                .phone(u.getPhone())
                .email(u.getEmail())
                .role(u.getRole())
                .status(u.getStatus())
                .createTime(u.getCreateTime())
                .build();
    }
}
