package com.preciazo.platform.iam.infrastructure.authorization.sfs;

import com.preciazo.platform.iam.domain.repositories.UserRepository;
import com.preciazo.platform.iam.application.internal.AccountAccessPolicy;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import java.util.Locale;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository users;
    private final AccountAccessPolicy accessPolicy;

    public UserDetailsServiceImpl(UserRepository users, AccountAccessPolicy accessPolicy) {
        this.users = users;
        this.accessPolicy = accessPolicy;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var user = users.findByEmail(email.strip().toLowerCase(Locale.ROOT))
                .filter(account -> accessPolicy.accountEnabled(account.getEmail()))
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        var roles = accessPolicy.effectiveRoles(user);
        if (roles.isEmpty()) throw new UsernameNotFoundException("User not found");
        return UserDetailsImpl.build(user, roles);
    }
}
