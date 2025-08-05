package com.future.domain;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.beans.Transient;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;


/**
 * 登录用户详情
 *
 *
 */

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class LoginUserDetails implements UserDetails {
    private User user;
    private List<String> permissions;

    public LoginUserDetails() {
        super();
    }

    public LoginUserDetails(User user) {
        this.user = user;
    }

    public LoginUserDetails( User user,List<String> permissions) {
        this.user = user;
        this.permissions = permissions;
    }

    /**
     * SimpleGrantedAuthority 不可以被序列化的原因
     *  1.类被final修饰，无法通过setter方法反序列化
     *  2.没有无参构造器。
     *      很多序列化框架（如 登录所用Jackson、Java 原生序列化）
     *      在反序列化时需要无参构造器来重建对象，
     *      而 SimpleGrantedAuthority 没有提供，可能导致反序列化失败。

     *     如何阻止字段序列化?
     *     @JSONField(serialize = false)    //仅对 FastJSON 序列化框架 有效
     *     @Transient //仅Java 原生序列化机制有效 hutool默认支持 JDK 标准注解 @Transient
     *     @JsonIgnore  //仅对 Jackson 序列化框架 有效

     *     本项目登录用的jackson
     *     redis缓存用的hutool的JSONUtil
     */
    @JsonIgnore
    private transient List<SimpleGrantedAuthority> authorities;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if(authorities!=null){
            return authorities;
        }
        //把permissions中的String类型的权限信息封装成SimpleGrantedAuthority对象
        authorities=permissions.stream()
                           .map(SimpleGrantedAuthority::new)
                           .collect(Collectors.toList());
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getUsername();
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