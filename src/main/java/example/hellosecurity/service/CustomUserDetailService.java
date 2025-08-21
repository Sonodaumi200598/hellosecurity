package example.hellosecurity.service;

import example.hellosecurity.domain.CustomUserDetails;
import example.hellosecurity.domain.User;
import example.hellosecurity.repository.UserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailService implements UserDetailsService {

    @Resource
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // 从数据库中查找用户，Spring Security会自动处理密码匹配
        Optional<User> userOptional = userRepository.findByEmail(username);
        if (userOptional.isEmpty()) {
            throw new UsernameNotFoundException("用户不存在!");
        }

        User user = userOptional.get();
        // 创建 CustomUserDetails 实例
        CustomUserDetails userDetails = new CustomUserDetails(user);

        // TODO: 从数据库中加载用户的角色和权限，并将其转换为 GrantedAuthority
        // 由于日志显示 Spring Data 没有正确加载你的 Authority/Role Repositories，
        // 这里暂时硬编码一个权限，以确保逻辑能够继续运行
        // 在修复你的 Repository 配置后，应该从数据库中动态加载权限
        List<GrantedAuthority> authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_test"));
        userDetails.setAuthorities(authorities);

        return userDetails;
    }
}
