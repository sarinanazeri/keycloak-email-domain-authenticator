
package com.example.keycloak.authenticator;

import jakarta.ws.rs.core.Response;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import java.util.Locale;

public class EmailDomainAuthenticator implements Authenticator {

    private static final String BLOCKED_DOMAIN = "block.com";

    @Override
    public void authenticate(AuthenticationFlowContext context) {

        UserModel user = context.getUser();

        if (user == null) {
            context.failure(AuthenticationFlowError.INVALID_USER);
            return;
        }

        String email = user.getEmail();

        if (email == null || email.isBlank()) {
            context.failure(AuthenticationFlowError.INVALID_USER);
            return;
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.endsWith("@" + BLOCKED_DOMAIN)) {

            Response challenge = context.form()
                    .setError("emailDomainBlocked")
                    .createErrorPage(Response.Status.FORBIDDEN);

            context.failureChallenge(
                    AuthenticationFlowError.INVALID_USER,
                    challenge
            );

            return;
        }

        context.success();
    }

    @Override
    public void action(AuthenticationFlowContext context) {
    }

    @Override
    public boolean requiresUser() {
        return true;
    }

    @Override
    public boolean configuredFor(
            KeycloakSession session,
            RealmModel realm,
            UserModel user
    ) {
        return true;
    }

    @Override
    public void setRequiredActions(
            KeycloakSession session,
            RealmModel realm,
            UserModel user
    ) {
    }

    @Override
    public void close() {
    }
}
