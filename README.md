# Keycloak Custom Email Domain Authenticator

A custom Keycloak Authenticator Provider developed with Java and Maven.

This provider blocks users from logging in when their email address belongs to the `block.com` domain. Users with other email domains can log in normally.

## Features

- Custom Keycloak Authenticator Provider.
- Blocks login attempts from the `block.com` email domain.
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

```bash
cp .env.example .env
```

On Windows PowerShell, you can also use:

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

After building the provider, start Keycloak using Docker Compose:

```bash
docker compose up -d
```

Keycloak will be available at:

```text
http://localhost:8080
```

The provider JAR and custom theme are mounted into the Keycloak container through Docker Compose.

To view Keycloak logs:

```bash
docker compose logs -f keycloak
```

To restart Keycloak after rebuilding the provider:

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

Create the following two users in `test-realm`:

| Username | Email | Expected Result |
|---|---|---|
| testuser | testuser@gmail.com | Login allowed |
| blockeduser | blockeduser@block.com | Login blocked |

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

## Testing

Open the following URL:

```text
http://localhost:8080/realms/test-realm/account
```

### Test 1: Allowed User

Log in using:

```text
Username: testuser
Email: testuser@gmail.com
```

Expected result: Login succeeds.

### Test 2: Blocked User

Log in using:

```text
Username: blockeduser
Email: blockeduser@block.com
```

Expected result: Login is rejected and the custom Persian error message is displayed:

```text
ورود با ایمیل این دامنه مجاز نیست.
```

## Custom Error Message

The Persian error message is defined in:

```text
themes/custom-email-theme/login/messages/messages_fa.properties
```

The message key used by the authenticator is:

```properties
emailDomainBlocked=ورود با ایمیل این دامنه مجاز نیست.
```

## Notes

- The blocked email domain is currently hardcoded as `block.com`.
- The custom authenticator is registered through the Java Service Provider Interface (SPI).
- The provider JAR is built with Maven and mounted into the Keycloak container.
- The Keycloak data volume is persisted through Docker Compose.

## License

This project was developed as a custom Keycloak authenticator implementation.