package net.codejava.utils;

import lombok.Getter;
import net.codejava.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

@Getter
public class AppUserDetails implements UserDetails {

    private final Long   id;
    private final String email;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;
    private Long vendorId;

    public AppUserDetails(User user) {
        this.id           = user.getId();
        this.email        = user.getEmail();
        this.password     = user.getPassword();
        this.authorities  = List.of(
                new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
    }

    public void setVendorId(Long vendorId) {
        this.vendorId = vendorId;
    }

    @Override public String  getUsername()              { return email; }
    @Override public boolean isAccountNonExpired()      { return true;  }
    @Override public boolean isAccountNonLocked()       { return true;  }
    @Override public boolean isCredentialsNonExpired()  { return true;  }
    @Override public boolean isEnabled()                { return true;  }
}
