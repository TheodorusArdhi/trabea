package com.xacc.trabea.Auth.userDetails;

import com.xacc.trabea.User.User;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Getter
public class AuthUserDetails implements UserDetails {
    private final User user;
    private final String activeRole;

    public AuthUserDetails(User user, String activeRole) {
        this.user = user;
        this.activeRole = activeRole;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        List<GrantedAuthority> authorities = new ArrayList<>();
        // Jika activeRole diset khusus (Single Active Role)
        if (activeRole != null && !activeRole.isBlank()) {
            authorities = List.of(new SimpleGrantedAuthority("ROLE_" + activeRole.toUpperCase()));
        }

        // PENYESUAIAN: Loop langsung dari user.getRoles()
//        for (Role role : user.getRoles()) {
//            authorities.add(new SimpleGrantedAuthority("ROLE_" + role.getName().toUpperCase()));
//        }
        return authorities;
    }

    @Override
    public String getPassword() {
        return user.getPassword();
    }

    @Override
    public String getUsername() {
        return user.getWorkEmail();
    }
}
