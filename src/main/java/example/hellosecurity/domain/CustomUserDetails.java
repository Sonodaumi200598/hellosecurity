package example.hellosecurity.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class CustomUserDetails extends User implements UserDetails {

    // 添加 authorities 字段来存储权限列表
    private Collection<GrantedAuthority> authorities;

    public CustomUserDetails(User customUser) {
        super(customUser.getId(), customUser.getUsername(),
                customUser.getPassword(), customUser.getNickname(), customUser.getEmail());
        // 确保在初始化时设置一个默认权限，或者从数据库中加载
        this.authorities = Collections.singletonList(new SimpleGrantedAuthority("ROLE_test"));
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return this.authorities;
    }

    @Override
    public String getUsername() {
        return super.getEmail();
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
        return true;
    }
}
