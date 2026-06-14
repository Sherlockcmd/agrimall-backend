package com.agrimall.security;

import com.agrimall.entity.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;

/**
 * 登录用户详情：封装数据库用户与 Spring Security 权限（ROLE_USER / ROLE_ADMIN）。
 */
@Getter
public class AgrimallUserDetails implements UserDetails {

    private final Long userId;
    private final String username;
    private final String password;
    private final boolean enabled;
    private final Collection<? extends GrantedAuthority> authorities;

    public AgrimallUserDetails(Long userId, String username, String password,
                               boolean enabled, Collection<? extends GrantedAuthority> authorities) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.enabled = enabled;
        this.authorities = authorities;
    }

    public static AgrimallUserDetails fromEntity(User u) {
        String roleAuthority = (u.getRole() != null && u.getRole() == 1)
                ? "ROLE_ADMIN"
                : "ROLE_USER";
        Collection<GrantedAuthority> auths = Collections.singletonList(
                new SimpleGrantedAuthority(roleAuthority));
        boolean enabled = u.getStatus() == null || u.getStatus() == 1;
        return new AgrimallUserDetails(
                u.getId(),
                u.getUsername(),
                u.getPassword(),
                enabled,
                auths
        );
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
