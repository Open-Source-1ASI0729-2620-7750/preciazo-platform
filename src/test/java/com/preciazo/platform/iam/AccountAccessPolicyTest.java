package com.preciazo.platform.iam;

import com.preciazo.platform.iam.application.internal.AccountAccessPolicy;
import com.preciazo.platform.iam.domain.model.aggregates.User;
import com.preciazo.platform.iam.domain.model.entities.Role;
import com.preciazo.platform.iam.domain.model.valueobjects.Roles;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AccountAccessPolicyTest {
    @Test
    void cloudAndProdKeepDemoAccountsDisabledEvenWithDemoProfile() {
        for (String profile : List.of("cloud", "prod")) {
            var env = new MockEnvironment();
            env.setActiveProfiles(profile, "demo");
            var policy = new AccountAccessPolicy(env, "");
            assertThat(policy.demoEnabled()).isFalse();
            assertThat(policy.accountEnabled(AccountAccessPolicy.DEMO_ADMIN)).isFalse();
            assertThat(policy.accountEnabled("operator@example.test")).isTrue();
        }
    }

    @Test
    void onlyTheConfiguredAdminKeepsTheStoredAdministratorRoleOutsideDemo() {
        var env = new MockEnvironment();
        env.setActiveProfiles("prod");
        var policy = new AccountAccessPolicy(env, "operator@example.test");
        var roleSet = List.of(Role.create(Roles.ROLE_BUYER), Role.create(Roles.ROLE_ADMIN));
        var operator = User.create("operator@example.test", "Operator", "test hash", roleSet, Instant.EPOCH);
        var other = User.create("other@example.test", "Other", "test hash", roleSet, Instant.EPOCH);

        assertThat(policy.effectiveRoles(operator)).containsExactly("ROLE_ADMIN", "ROLE_BUYER");
        assertThat(policy.effectiveRoles(other)).containsExactly("ROLE_BUYER");
    }
}
