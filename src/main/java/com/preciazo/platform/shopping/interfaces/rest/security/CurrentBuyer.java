package com.preciazo.platform.shopping.interfaces.rest.security;

import com.preciazo.platform.iam.domain.model.valueobjects.Roles;
import com.preciazo.platform.shared.interfaces.rest.security.AuthenticatedPrincipal;
import org.jspecify.annotations.Nullable;
import java.security.Principal;

/** Uses only a server-supplied principal; never accepts an owner header/body or an anonymous default. */
public final class CurrentBuyer {
    private CurrentBuyer() { }
    public static long requireId(@Nullable Principal principal) {
        return AuthenticatedPrincipal.requireAnyRole(principal, Roles.ROLE_BUYER.name());
    }
}
