package com.example.pixelblog.security;

import com.example.pixelblog.entity.User;
import com.example.pixelblog.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * JWT 认证过滤器：解析 Authorization: Bearer &lt;token&gt;，校验通过后把当前用户注入 SecurityContext。
 * <p>不标注 @Component，由 SecurityConfig 在过滤器链中直接实例化，避免被 Servlet 容器重复注册。</p>
 * <p>token 无效 / 过期时不直接报错，仅不设置认证信息，由后续授权规则决定 401 或放行。</p>
 */
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String ROLE_PREFIX = "ROLE_";

    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Override
    protected void doFilterInternal(final HttpServletRequest request,
                                    final HttpServletResponse response,
                                    final FilterChain filterChain) throws ServletException, IOException {
        final String token = resolveToken(request);
        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            final Optional<Claims> claims = jwtService.parseToken(token);
            claims.ifPresent(value -> authenticate(value, request));
        }
        filterChain.doFilter(request, response);
    }

    private String resolveToken(final HttpServletRequest request) {
        final String header = request.getHeader(AUTHORIZATION_HEADER);
        if (!StringUtils.hasText(header) || !header.startsWith(BEARER_PREFIX)) {
            return null;
        }
        final String token = header.substring(BEARER_PREFIX.length()).trim();
        return token.isEmpty() ? null : token;
    }

    /**
     * 依据 token 中的 userId 重新加载用户：用户被删除或角色变更立即生效
     */
    private void authenticate(final Claims claims, final HttpServletRequest request) {
        final Long userId;
        try {
            userId = Long.valueOf(claims.getSubject());
        } catch (NumberFormatException e) {
            return;
        }
        final User user = userMapper.selectById(userId);
        if (user == null) {
            return;
        }
        final AuthUser principal = new AuthUser(user.getId(), user.getUsername(), user.getRole());
        final var authorities = List.of(new SimpleGrantedAuthority(ROLE_PREFIX + user.getRole()));
        final var authentication = new UsernamePasswordAuthenticationToken(principal, null, authorities);
        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authentication);
    }
}
