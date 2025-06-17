package com.stanica.vozkarte.security;

import com.stanica.vozkarte.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final User user;

    public CustomUserDetails(User user) {
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        // Pretvaramo rolu u GrantedAuthority (npr. "ROLE_USER")
        return List.of(new SimpleGrantedAuthority(user.getRole()));
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true; // ili staviš logiku ako želiš
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // ili staviš logiku
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // ili staviš logiku
    }

    @Override
    public boolean isEnabled() {
        return user.getVerified(); // koristiš polje verified da odrediš da li je nalog aktivan
    }
}