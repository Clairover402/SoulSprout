package com.future.config;


import com.future.filter.JwtAuthenticationTokenFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;


/**
 * SpringSecurity配置类
 * @EnableGlobalMethodSecurity(prePostEnabled = true)
 * 用于开启四个方法级别的权限控制的注解 如@PreAuthorize("hasAuthority('system:dept:list')")
 */
@Configuration
@EnableGlobalMethodSecurity(prePostEnabled = true)

public class SecurityConfig extends WebSecurityConfigurerAdapter {

@Autowired
    JwtAuthenticationTokenFilter jwtAuthenticationTokenFilter;

    //创建BCryptPasswordEncoder注入容器
    @Bean
    public BCryptPasswordEncoder bCryptPasswordEncoder()
    {
        return new BCryptPasswordEncoder();
    }

// 替换为不加密的密码编码器（仅测试用）
//    @Bean
//    public PasswordEncoder passwordEncoder() {
//      // BCryptPasswordEncoder 替换为 NoOpPasswordEncoder
//      return NoOpPasswordEncoder.getInstance();
//    }

    //给AuthenticationManager注册成Bean
    //方便LoginService调用authenticate方法完成认证
    @Bean
    @Override
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }


    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                //关闭csrf
                .csrf().disable()
                //不通过Session获取SecurityContext
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                .and()
                .authorizeRequests()
                // 允许匿名访问
                .antMatchers(
                        "/accountLogin",
                        "/emailLogin",
                        "/register",
                        "/sendCode",
                        "/permission/**",
                        "/role/**"
                ).anonymous()


                .antMatchers(
                 "/swagger-resources/**",
                 "/swagger-ui.html",
                 "/v2/api-docs",
                 "/webjars/**",
                 "/swagger-ui/**"
                ).permitAll()
                //.anonymous()未登录可以访问
                //.permitAll(),不管登没登陆都可以访问(适用于静态资源)
                // 除上面外的所有请求全部需要鉴权认证
                .anyRequest().authenticated();

        //JWT过滤器要放在UsernamePasswordAuthenticationFilter之前
        http.addFilterBefore(jwtAuthenticationTokenFilter, UsernamePasswordAuthenticationFilter.class);
    }
}
