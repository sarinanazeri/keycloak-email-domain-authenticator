
package com.example.keycloak.authenticator;

import jakarta.ws.rs.core.Response;

import org.keycloak.authentication.AuthenticationFlowContext;
import org.keycloak.authentication.AuthenticationFlowError;
import org.keycloak.authentication.Authenticator;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.RealmModel;
import org.keycloak.models.UserModel;

import java.util.Locale;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

public class EmailDomainAuthenticator implements Authenticator {

    private static final Logger LOG =
            Logger.getLogger(EmailDomainAuthenticator.class.getName());

    @Override
    public void authenticate(AuthenticationFlowContext context) {

        try {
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

            String blockedDomain = getBlockedDomain(context);

            if (blockedDomain == null || blockedDomain.isBlank()) {
                LOG.severe("Blocked email domain is missing from authenticator configuration.");
                context.failure(AuthenticationFlowError.INTERNAL_ERROR);
                return;
            }

            blockedDomain = blockedDomain.trim().toLowerCase(Locale.ROOT);
            email = email.trim().toLowerCase(Locale.ROOT);

            if (!isValidDomain(blockedDomain)) {
                LOG.severe("Invalid blocked email domain configuration.");
                context.failure(AuthenticationFlowError.INTERNAL_ERROR);
                return;
            }

            if (email.endsWith("@" + blockedDomain)) {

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

        } catch (Exception e) {

            LOG.log(
                    Level.SEVERE,
                    "Unexpected error in Email Domain Authenticator.",
                    e
            );

            context.failure(AuthenticationFlowError.INTERNAL_ERROR);
        }
    }

    private String getBlockedDomain(AuthenticationFlowContext context) {

        if (context.getAuthenticatorConfig() == null) {
            return null;
        }

        Map<String, String> config =
                context.getAuthenticatorConfig().getConfig();

        if (config == null) {
            return null;
        }

        return config.get(
                EmailDomainAuthenticatorFactory.BLOCKED_DOMAIN
        );
    }

    private boolean isValidDomain(String domain) {

        return domain.matches(
                "^[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]*[a-zA-Z0-9])?)+$"
        );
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
