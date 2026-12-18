package com.example.keycloak.authenticator;

import org.keycloak.Config;
import org.keycloak.authentication.Authenticator;
import org.keycloak.authentication.AuthenticatorFactory;
import org.keycloak.models.AuthenticationExecutionModel;
import org.keycloak.models.KeycloakSession;
import org.keycloak.models.KeycloakSessionFactory;
import org.keycloak.provider.ProviderConfigProperty;

import java.util.List;

public class EmailDomainAuthenticatorFactory implements AuthenticatorFactory {

    public static final String PROVIDER_ID = "email-domain-authenticator";

    public static final String BLOCKED_DOMAIN = "blockedDomain";

    private static final String DEFAULT_BLOCKED_DOMAIN = "block.com";

    @Override
    public Authenticator create(KeycloakSession session) {
        return new EmailDomainAuthenticator();
    }

    @Override
    public void init(Config.Scope config) {
    }

    @Override
    public void postInit(KeycloakSessionFactory factory) {
    }

    @Override
    public void close() {
    }

    @Override
    public String getId() {
        return PROVIDER_ID;
    }

    @Override
    public String getDisplayType() {
        return "Email Domain Blocker";
    }

    @Override
    public String getHelpText() {
        return "Blocks users whose email matches the configured domain.";
    }

    @Override
    public List<ProviderConfigProperty> getConfigProperties() {

        ProviderConfigProperty property = new ProviderConfigProperty();

        property.setName(BLOCKED_DOMAIN);
        property.setLabel("Blocked Email Domain");
        property.setType(ProviderConfigProperty.STRING_TYPE);
        property.setDefaultValue(DEFAULT_BLOCKED_DOMAIN);
        property.setRequired(true);
        property.setHelpText(
                "Enter the email domain to block, for example: block.com"
        );

        return List.of(property);
    }

    @Override
    public boolean isConfigurable() {
        return true;
    }

    @Override
    public boolean isUserSetupAllowed() {
        return false;
    }

    @Override
    public String getReferenceCategory() {
        return null;
    }

    @Override
    public AuthenticationExecutionModel.Requirement[] getRequirementChoices() {
        return new AuthenticationExecutionModel.Requirement[]{
                AuthenticationExecutionModel.Requirement.REQUIRED,
                AuthenticationExecutionModel.Requirement.DISABLED
        };
    }
}