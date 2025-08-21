package example.hellosecurity.filter;


import cn.hutool.core.util.StrUtil;
import cn.hutool.jwt.JWT;
import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import example.hellosecurity.domain.CustomUserDetails;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.annotation.Resource;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {


    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Resource
    private RequestMatcher[] notAuthenticationMatchers;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (!requireAuthentication(request)) {
            filterChain.doFilter(request, response);
            return;
        }
        String token = request.getHeader("Authorization");
        if (StrUtil.isEmpty(token)) {
            throw new BadCredentialsException("令牌为空，请重新登录!");
        }
        if (!StrUtil.startWith(token, "Bearer ")) {
            throw new BadCredentialsException("令牌类型错误，请重新登录");
        }
        token = token.substring(7);
        JWTSigner jwtSigner = JWTSignerUtil.hs512("yingyingying".getBytes(StandardCharsets.UTF_8));
        if (!JWTUtil.verify(token, jwtSigner)) {
            throw new BadCredentialsException("令牌错误，请重新登录!");
        }
        JWT jwt = JWTUtil.parseToken(token);
        String username = (String) jwt.getPayload().getClaim("username");
        Object storedObject = redisTemplate.opsForHash().get("login-user", username);
        CustomUserDetails userDetails = null;

        try {
            if (storedObject instanceof CustomUserDetails) {
                userDetails = (CustomUserDetails) storedObject;
            } else {
                // 如果类型不匹配，或者对象为空，抛出异常
                throw new BadCredentialsException("令牌超时，请重新登录");
            }
        } catch (Exception e) {
            // 捕获所有可能的反序列化异常
            throw new BadCredentialsException("令牌超时，请重新登录", e);
        }

        if (userDetails == null) {
            throw new BadCredentialsException("令牌超时， 请重新登录");
        }
        // 获取用户权限，即使从 Redis 中取出的权限列表有问题，也重新创建一个
        List<GrantedAuthority> authorities = new ArrayList<>();
        if (userDetails.getAuthorities() != null && !userDetails.getAuthorities().isEmpty()) {
            authorities.addAll(userDetails.getAuthorities());
        } else {
            // 如果从 Redis 中没有获取到权限，给一个默认的
            authorities.add(new SimpleGrantedAuthority("ROLE_test"));
        }

        SecurityContextHolder.getContext().setAuthentication(
                UsernamePasswordAuthenticationToken.authenticated(userDetails, null, authorities)
        );

        filterChain.doFilter(request, response); // 一定要调用

    }


    public boolean requireAuthentication(HttpServletRequest request) {
        String path = request.getRequestURI();
        // 登录接口直接放行
        if ("/login".equals(path)) {
            return false;
        }
        if (notAuthenticationMatchers == null || notAuthenticationMatchers.length == 0) {
            return true;
        }
        for (RequestMatcher requestMatcher : notAuthenticationMatchers) {
            if (requestMatcher.matches(request)) {
                return false;
            }
        }
        return true;
    }
}
