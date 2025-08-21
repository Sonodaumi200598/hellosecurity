package example.hellosecurity.config;

import example.hellosecurity.domain.User;
import example.hellosecurity.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Configuration
    public class DataInitializer {

        @Autowired
        private UserRepository userRepository;

        @Autowired
        private PasswordEncoder passwordEncoder;

        @Bean
        public ApplicationRunner initializePassword() {
            return args -> {
                // 假设你要更新的用户邮箱是 "test@example.com"
                User user = userRepository.findByEmail("user")
                        .orElse(null);

                if (user != null) {
                    // 对密码进行加密
                    String encodedPassword = passwordEncoder.encode("123456");

                    // 更新用户的密码
                    user.setPassword(encodedPassword);

                    // 保存到数据库
                    userRepository.save(user);

                    System.out.println("密码已成功更新!");
                }
            };
        }
    }
}
