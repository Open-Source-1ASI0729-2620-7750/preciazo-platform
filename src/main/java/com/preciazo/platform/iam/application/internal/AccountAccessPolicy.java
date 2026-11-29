package com.preciazo.platform.iam.application.internal;

import com.preciazo.platform.iam.domain.model.aggregates.User;
import com.preciazo.platform.iam.domain.model.valueobjects.Roles;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Component
public class AccountAccessPolicy {
    public static final String DEMO_BUYER = "carlos.mendoza@preciazo.pe";
    public static final String DEMO_MERCHANT = "alberto.ramos@preciazo.pe";
    public static final String DEMO_ADMIN = "admin@preciazo.pe";
    private static final Set<String> DEMO_EMAILS = Set.of(DEMO_BUYER, DEMO_MERCHANT, DEMO_ADMIN);

    private final boolean demoEnabled;
    private final String adminEmail;

    public AccountAccessPolicy(Environment environment,
                               @Value("${PRECIAZO_ADMIN_EMAIL:}") String adminEmail) {
        this.demoEnabled = environment.matchesProfiles("(demo | test) & !cloud & !prod");
        this.adminEmail = adminEmail.strip().toLowerCase(Locale.ROOT);
    }

    public boolean demoEnabled() {
        return demoEnabled;
    }

    public boolean accountEnabled(String email) {
        return demoEnabled || !DEMO_EMAILS.contains(email);
    }

    public static boolean reservedForDemo(String email) {
        return DEMO_EMAILS.contains(email.strip().toLowerCase(Locale.ROOT));
    }

    public List<String> effectiveRoles(User user) {
        boolean trustedAdmin = user.getEmail().equals(adminEmail)
                || (demoEnabled && user.getEmail().equals(DEMO_ADMIN));
        return user.getRoleNames().stream()
                .filter(role -> trustedAdmin || !Roles.ROLE_ADMIN.name().equals(role))
                .toList();
    }
}
