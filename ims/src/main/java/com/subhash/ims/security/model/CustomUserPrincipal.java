package com.subhash.ims.security.model;

import com.subhash.ims.entity.User;
import lombok.Getter;
import jakarta.annotation.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserPrincipal implements UserDetails {

    private final User user;

    public CustomUserPrincipal(User user) {
        this.user = user;
    }

    /**
     * Returns the user's authorities (roles).
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of( new SimpleGrantedAuthority("ROLE_" + user.getRole().getName().name()));
    }

    /**
     * Returns the encoded password.
     */
    @Override
    public @Nullable String getPassword() {
        return user.getPassword();
    }

    /**
     * Spring Security username.
     * We use email as the username.
     */
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    /**
     * Whether the account is not expired.
     */
    @Override
    public boolean isAccountNonExpired() {
        return UserDetails.super.isAccountNonExpired();
    }

    /**
     * Whether credentials are not locked.
     */
    @Override
    public boolean isAccountNonLocked() {
        return UserDetails.super.isAccountNonLocked();
    }

    /**
     * Whether credentials are not expired.
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return UserDetails.super.isCredentialsNonExpired();
    }

    /**
     * Whether the account is enabled.
     */
    @Override
    public boolean isEnabled() {
        return UserDetails.super.isEnabled();
    }
}
