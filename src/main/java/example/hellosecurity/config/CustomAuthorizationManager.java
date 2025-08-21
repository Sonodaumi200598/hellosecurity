package example.hellosecurity.config;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;
import org.springframework.stereotype.Component;

import javax.servlet.http.HttpServletRequest;
import java.util.Collection;
import java.util.function.Supplier;


@Component
public class CustomAuthorizationManager implements AuthorizationManager<RequestAuthorizationContext> {

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authentication, RequestAuthorizationContext requestAuthorizationContext) {
        // 直接从 Authentication 对象中获取权限
        Collection<? extends GrantedAuthority> authorities = authentication.get().getAuthorities();
        HttpServletRequest request = requestAuthorizationContext.getRequest();

        // 遍历用户的权限，检查是否有匹配当前请求的权限
        boolean hasPermission = false;
        for (GrantedAuthority authority : authorities) {
            // 注意：这里的权限字符串格式应该和你的 AntPathRequestMatcher 匹配
            // 例如，如果权限字符串是 "GET:/test"，那么这里也应该使用这个格式
            // 这里我们假设权限字符串就是 URL 和 HTTP 方法
            String[] parts = authority.getAuthority().split(":");
            if (parts.length == 2) {
                String method = parts[0];
                String url = parts[1];
                AntPathRequestMatcher antPathRequestMatcher = new AntPathRequestMatcher(url, method);
                if (antPathRequestMatcher.matches(request)) {
                    hasPermission = true;
                    break;
                }
            } else if ("ROLE_test".equals(authority.getAuthority())) {
                // 处理 "ROLE_test" 权限，如果你的权限设计中包含这种通用权限
                hasPermission = true;
                break;
            }
        }

        if (hasPermission) {
            return new AuthorizationDecision(hasPermission);
        }

        // 如果没有匹配的权限，抛出访问拒绝异常
        throw new AccessDeniedException("没有权限访问！");
    }
}
