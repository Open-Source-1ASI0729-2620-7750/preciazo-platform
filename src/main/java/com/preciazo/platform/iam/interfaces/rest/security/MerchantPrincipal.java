package com.preciazo.platform.iam.interfaces.rest.security;

import com.preciazo.platform.iam.domain.model.valueobjects.Roles;
import com.preciazo.platform.iam.infrastructure.authorization.sfs.UserDetailsImpl;
import com.preciazo.platform.shared.application.result.ApplicationError;
import com.preciazo.platform.shared.application.result.ApplicationErrorException;
import com.preciazo.platform.shared.interfaces.rest.security.AuthenticatedPrincipal;
import org.springframework.security.core.Authentication;

import java.security.Principal;

public final class MerchantPrincipal {
    private MerchantPrincipal() { }

    public static String requireOwnerEmail(Principal principal) {
        AuthenticatedPrincipal.requireAnyRole(principal, Roles.ROLE_MERCHANT.name());
        if (principal instanceof Authentication authentication
                && authentication.getPrincipal() instanceof UserDetailsImpl account) {
            return account.getEmail();
        }
        throw new ApplicationErrorException(
                new ApplicationError("AUTHENTICATION_REQUIRED", "Authentication is required"));
    }
}
