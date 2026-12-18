# Keycloak Custom Email Domain Authenticator

A custom Keycloak Authenticator Provider developed with Java and Maven.

This provider blocks users from logging in when their email address belongs to a configurable email domain. The blocked domain can be changed directly from the Keycloak Admin Console without modifying the Java code or rebuilding the JAR.

## Features

- Custom Keycloak Authenticator Provider.
- Dynamically configurable blocked email domain.
- Configure the blocked domain through the Keycloak Admin Console.
- Default blocked domain: `block.com`.
- Allows users with other email domains.
- Displays a custom Persian error message for blocked users.
- Integrates with Keycloak Browser Authentication Flow.
- Includes a custom Keycloak login theme.

## Technologies

- Java 21
- Maven
- Keycloak 26.8.3
- Docker Compose
- Jakarta REST API

## Project Structure

```text
Keycloak-custom-authenticator/
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/keycloak/authenticator/
│       │       ├── EmailDomainAuthenticator.java
│       │       └── EmailDomainAuthenticatorFactory.java
│       └── resources/
│           └── META-INF/
│               └── services/
│                   └── org.keycloak.authentication.AuthenticatorFactory
├── themes/
│   └── custom-email-theme/
│       └── login/
│           ├── theme.properties
│           └── messages/
│               ├── messages_en.properties
│               └── messages_fa.properties
├── .env.example
├── .gitignore
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Prerequisites

Make sure the following tools are installed:

- Java 21
- Maven
- Docker Desktop
- Git

## Configuration

Create a `.env` file in the project root directory.

You can copy the example file:

```powershell
Copy-Item .env.example .env
```

Edit `.env` and set your Keycloak administrator credentials:

```dotenv
KC_BOOTSTRAP_ADMIN_USERNAME=admin
KC_BOOTSTRAP_ADMIN_PASSWORD=your-secure-password
```

Do not commit the `.env` file to GitHub.

## Build the Provider

Open a terminal in the project root directory and run:

```bash
mvn clean package
```

After a successful build, the provider JAR will be available at:

```text
target/keycloak-custom-authenticator.jar
```

## Run Keycloak

Start Keycloak using Docker Compose:

```bash
docker compose up -d
```

Keycloak will be available at:

http://localhost:8080

The provider JAR and custom theme are mounted into the Keycloak container through Docker Compose.

To view Keycloak logs:

```bash
docker compose logs -f keycloak
```

To restart Keycloak:

```bash
docker compose restart
```

## Configure Keycloak

### 1. Create a Realm

1. Open the Keycloak Admin Console.
2. Log in using the administrator credentials.
3. Create a realm named:

```text
test-realm
```

### 2. Configure the Login Theme

1. Open **Realm settings → Themes**.
2. Select `custom-email-theme` as the Login theme.
3. Save the changes.

### 3. Configure Localization

1. Open **Realm settings → Localization**.
2. Enable Internationalization.
3. Add Persian to Supported locales.
4. Set Persian as the Default locale.
5. Save the changes.

### 4. Create Test Users

Create the following users in `test-realm`:

| Username | Email |
|---|---|
| testuser | testuser@gmail.com |
| blockeduser | blockeduser@block.com |

Enable both users and set a non-temporary password for each account.

### 5. Configure the Browser Flow

1. Open **Authentication → Flows**.
2. Duplicate the built-in `browser` flow.
3. Name the new flow:

```text
browser-with-email-domain-check
```

4. Add the `Email Domain Blocker` execution to the custom flow after the username/password authentication step.
5. Set its requirement to `Required`.
6. Use **Action → Bind flow** to bind the custom flow as the realm's Browser flow.

### 6. Configure the Blocked Email Domain

1. Open **Authentication → Flows**.
2. Open `browser-with-email-domain-check`.
3. Find the `Email Domain Blocker` execution.
4. Click its configuration (gear) icon.
5. Enter an Alias, for example:

```text
block-domain-check
```

6. Set **Blocked Email Domain** to the desired domain.

Example:

```text
block.com
```

7. Save the configuration.

The default blocked domain is `block.com`.

The administrator can change this value at any time from the Keycloak Admin Console without modifying the Java code or rebuilding the provider JAR.

## Testing

Open the following URL:

http://localhost:8080/realms/test-realm/account

### Test 1: Blocked Domain

Set the **Blocked Email Domain** configuration to:

```text
gmail.com
```

Log in using:

```text
Username: testuser
Email: testuser@gmail.com
```

Expected result: Login is rejected and the custom Persian error message is displayed.

### Test 2: Allowed Domain

Keep the blocked domain set to:

```text
gmail.com
```

Log in using:

```text
Username: blockeduser
Email: blockeduser@block.com
```

Expected result: Login succeeds.

### Test 3: Change the Configuration

Change the blocked domain back to:

```text
block.com
```

Save the configuration and test both users again.

Expected results:

- `testuser@gmail.com`: Login allowed.
- `blockeduser@block.com`: Login blocked.

These tests demonstrate that the blocked domain is dynamically configurable through the Keycloak Admin Console.

## Custom Error Message

The Persian error message is defined in:

```text
themes/custom-email-theme/login/messages/messages_fa.properties
```

The message key used by the authenticator is:

```properties
emailDomainBlocked=ورود با ایمیل این دامنه مجاز نیست.
```

## Technical Notes

- The blocked email domain is configurable through `ProviderConfigProperty`.
- The default domain is `block.com`.
- The authenticator reads its configuration through `AuthenticationFlowContext`.
- The provider is registered through the Java Service Provider Interface (SPI).
- The provider JAR is built with Maven and mounted into the Keycloak container.
- Keycloak data is persisted through a Docker Compose named volume.

## License

This project was developed as a custom Keycloak authenticator implementation.
