package example.hellosecurity.controller;

import cn.hutool.jwt.JWTUtil;
import cn.hutool.jwt.signers.JWTSigner;
import cn.hutool.jwt.signers.JWTSignerUtil;
import example.hellosecurity.controller.params.LoginParams;
import example.hellosecurity.domain.CustomUserDetails;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.GrantedAuthority;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
class LoginController {

    @Resource
    private AuthenticationManager authenticationManager;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @PostMapping("/login")
    public String login(@RequestBody LoginParams loginParams) {
        UsernamePasswordAuthenticationToken usernamePasswordAuthenticationToken =
                UsernamePasswordAuthenticationToken.unauthenticated(loginParams.getUsername(), loginParams.getPassword());

        // 1. 调用认证管理器进行认证
        Authentication authentication = authenticationManager.authenticate(usernamePasswordAuthenticationToken);

        // 2. 认证成功后，获取 CustomUserDetails 对象
        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        // 3. 显式地将权限从认证对象中设置到 userDetails 对象中，以确保其被正确序列化
        List<GrantedAuthority> authorities = authentication.getAuthorities().stream()
                .collect(Collectors.toList());
        userDetails.setAuthorities(authorities);

        // 4. 创建 JWT 令牌，使用登录时提供的 username
        Map<String, Object> payload = new HashMap<>();
        payload.put("username", loginParams.getUsername());
        payload.put("loginTime", LocalTime.now());
        JWTSigner jwtSigner = JWTSignerUtil.hs512("yingyingying".getBytes(StandardCharsets.UTF_8));
        String token = JWTUtil.createToken(payload, jwtSigner);

        // 5. 将包含正确权限的 userDetails 对象存入 Redis
        redisTemplate.opsForHash().put("login-user", userDetails.getUsername(), userDetails);

        return token;
    }

    @GetMapping("/check")
    public String checkPermission() {
        System.out.println("进入 /check 方法");
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_test".equals(a.getAuthority()))) {
            System.out.println("用户拥有 ROLE_test 权限");
            return "test";  // 返回字符串
        }
        System.out.println("用户没有权限");
        return "无权限";
    }
}
