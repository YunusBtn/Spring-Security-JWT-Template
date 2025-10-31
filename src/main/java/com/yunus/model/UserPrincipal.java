package com.yunus.model;

import jdk.dynalink.beans.StaticClass;
import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

public class UserPrincipal implements UserDetails {

    private static final long serialVersionUID = 1L;

    private User user;

    public UserPrincipal(User user) {
        this.user = user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role.getName().name()))
                .collect(Collectors.toList());
    }

    public String getSurname() {
        return user.getSurname();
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
    // Hesabın süresinin dolup dolmadığını kontrol eder
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    // Hesabın süresinin dolup dolmadığını kontrol eder
    public boolean isAccountNonLocked() {
        return true;
    }


    @Override
    // Kullanıcının kimlik bilgilerinin süresinin dolup dolmadığını kontrol eder
    public boolean isCredentialsNonExpired() {
        return true;
    }


    @Override
    // Kullanıcının aktif olup olmadığını kontrol eder
    public boolean isEnabled() {
        return true;
    }
}
