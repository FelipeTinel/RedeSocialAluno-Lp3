package com.redesocial.backend.security;

import java.util.Collection;
import java.util.List;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.redesocial.backend.model.Student;

import lombok.Getter;

@Getter
public class StudentUserDetails implements UserDetails{
    
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String email;
    private final String password;
    private final boolean enabled;
    private final List<GrantedAuthority> authorities;

    public StudentUserDetails (Student student)
    {
        this.id = student.getId();
        this.email = student.getEmail();
        this.password = student.getPasswordHash();
        this.enabled = student.getDeletedAt() == null;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_STUDENT")); 
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }

}
