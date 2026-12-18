# Keycloak Custom Email Domain Authenticator

A custom Keycloak Authenticator Provider developed using Java 21 and Maven.

This project extends Keycloak's Browser Authentication Flow with an additional authentication step that blocks users whose email addresses belong to a configurable domain.

The blocked email domain can be configured directly through the Keycloak Admin Console without modifying the Java source code or rebuilding the provider JAR.

The project also includes a custom Keycloak login theme with a Persian error message for blocked users and a Docker Compose configuration for running Keycloak.

---

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [How It Works](#how-it-works)
- [Prerequisites](#prerequisites)
- [Getting Started](#getting-started)
- [Build the Provider](#build-the-provider)
- [Run Keycloak](#run-keycloak)
- [Configure Keycloak](#configure-keycloak)
- [Configure the Blocked Domain](#configure-the-blocked-domain)
- [Testing](#testing)
- [Error Handling](#error-handling)
- [Troubleshooting](#troubleshooting)
- [Technical Notes](#technical-notes)

---

## Features

- Custom Keycloak Authenticator Provider.
- Blocks login attempts from a configurable email domain.
- Dynamically configurable blocked domain through the Keycloak Admin Console.
- Default blocked domain: `block.com`.
- Case-insensitive email and domain comparison.
- Email and domain validation.
- Allows users with other valid email domains.
- Custom Persian error message for blocked users.
- Integration with the Keycloak Browser Authentication Flow.
- Custom Keycloak login theme.
- Exception handling and application logging.
- Docker Compose deployment.

---

## Technology Stack

| Technology | Version / Usage |
|---|---|
| Java | 21 |
| Maven | Build and dependency management |
| Keycloak | 26.8.3 |
| Docker Compose | Container deployment |
| Jakarta REST API | HTTP response handling |
| Java SPI | Provider registration |

---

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

---

## How It Works

The custom authenticator is executed as part of the Keycloak Browser Authentication Flow.

The authentication process works as follows:

1. The user submits their username and password.
2. Keycloak authenticates the user.
3. The custom authenticator retrieves the authenticated user.
4. The user's email address is retrieved.
5. The authenticator reads the blocked domain from its execution configuration.
6. The email address and blocked domain are normalized and validated.
7. The email domain is compared with the configured blocked domain.

**Authentication results:**

- If the user's email belongs to the blocked domain, login is rejected and a custom error page is displayed.
- If the email belongs to another valid domain, authentication continues successfully.
- If required user information or configuration is missing or invalid, authentication fails safely.

---

## Prerequisites

Make sure the following tools are installed:

- Java Development Kit (JDK) 21
- Apache Maven
- Docker Desktop
- Git

---

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/sarinanazeri/keycloak-email-domain-authenticator.git

cd keycloak-email-domain-authenticator
```

### 2. Create the Environment File

Copy the example environment file:

**PowerShell:**

```powershell
Copy-Item .env.example .env
```

Edit the `.env` file and configure the Keycloak administrator credentials:

```dotenv
KC_BOOTSTRAP_ADMIN_USERNAME=admin
KC_BOOTSTRAP_ADMIN_PASSWORD=your-secure-password
```

**Important:** The `.env` file contains local credentials and must never be committed to GitHub.

---

## Build the Provider

Open a terminal in the project root directory and run:

```bash
mvn clean package
```

After a successful build, the provider JAR will be generated at:

```text
target/keycloak-custom-authenticator.jar
```

---

## Run Keycloak

Start Keycloak using Docker Compose:

```bash
docker compose up -d
```

Keycloak will be available at:

http://localhost:8080

The Docker Compose configuration mounts:

- The custom provider JAR into `/opt/keycloak/providers/`.
- The custom theme into `/opt/keycloak/themes/`.
- A named Docker volume for persistent Keycloak data.

### Verify the Container

Check the container status:

```bash
docker compose ps
```

View Keycloak logs:

```bash
docker compose logs -f keycloak
```

The provider should be loaded during Keycloak startup.

### Updating the Provider

Whenever the Java source code is modified:

1. Rebuild the provider:

```bash
mvn clean package
```

2. Recreate the Keycloak container:

```bash
docker compose up -d --force-recreate
```

This allows Keycloak to load the updated provider JAR.

---

## Configure Keycloak

### 1. Create a Realm

1. Open the Keycloak Admin Console.
2. Log in using the administrator credentials.
3. Create a new realm named:

```text
test-realm
```

### 2. Configure the Login Theme

1. Select the `test-realm` realm.
2. Open **Realm settings → Themes**.
3. Select `custom-email-theme` as the Login theme.
4. Save the changes.

### 3. Configure Localization

1. Open **Realm settings → Localization**.
2. Enable Internationalization.
3. Add Persian to Supported locales.
4. Set Persian as the Default locale.
5. Save the changes.

### 4. Create Test Users

Create the following users in `test-realm`:

| Username | Email | Purpose |
|---|---|---|
| testuser | testuser@gmail.com | Gmail test account |
| blockeduser | blockeduser@block.com | Blocked-domain test account |

For both users:

- Enable the account.
- Set an appropriate password.
- Make sure the password is not temporary.
- Ensure the email addresses are saved correctly.

### 5. Configure the Browser Authentication Flow

1. Open **Authentication → Flows**.
2. Duplicate the built-in `browser` flow.
3. Name the duplicated flow:

```text
browser-with-email-domain-check
```

4. Add the `Email Domain Blocker` execution to the custom flow after the username/password authentication step.
5. Set its requirement to `Required`.
6. Select **Action → Bind flow**.
7. Bind the custom flow as the realm's Browser flow.

### 6. Configure the Custom Authenticator

1. Open **Authentication → Flows**.
2. Open `browser-with-email-domain-check`.
3. Find the `Email Domain Blocker` execution.
4. Click the configuration (gear) icon.
5. Enter an Alias, for example:

```text
block-domain-check
```

6. Locate the **Blocked Email Domain** field.
7. Enter:

```text
block.com
```

8. Save the configuration.

The default blocked domain is `block.com`.

The administrator can change this configuration at any time through the Keycloak Admin Console without modifying the Java code or rebuilding the JAR.

---

## Testing

The following test scenarios were performed to verify the authenticator's behavior and dynamic configuration.

Open the Keycloak account login page:

http://localhost:8080/realms/test-realm/account

### Test 1: Block a User with the Configured Domain

Set **Blocked Email Domain** to:

```text
block.com
```

Log in using:

```text
Username: blockeduser
Email: blockeduser@block.com
```

**Expected result:**

- Login is rejected.
- The user cannot access the account.
- The custom Persian error message is displayed:

```text
ورود با ایمیل این دامنه مجاز نیست.
```

### Test 2: Allow a User with a Different Domain

Keep **Blocked Email Domain** set to:

```text
block.com
```

Log in using:

```text
Username: testuser
Email: testuser@gmail.com
```

**Expected result:**

Login succeeds because the email domain does not match the blocked domain.

### Test 3: Change the Blocked Domain to Gmail

Open the `Email Domain Blocker` configuration in the Keycloak Admin Console.

Change **Blocked Email Domain** to:

```text
gmail.com
```

Save the configuration.

Log in using:

```text
Username: testuser
Email: testuser@gmail.com
```

**Expected result:**

- Login is rejected.
- The custom Persian error message is displayed.

### Test 4: Verify That the Previous Domain Is Now Allowed

Keep the blocked domain set to:

```text
gmail.com
```

Log in using:

```text
Username: blockeduser
Email: blockeduser@block.com
```

**Expected result:**

Login succeeds because `block.com` is no longer the configured blocked domain.

### Test 5: Restore the Original Configuration

Change **Blocked Email Domain** back to:

```text
block.com
```

Save the configuration and test both users again.

**Expected results:**

| Username | Email | Expected Result |
|---|---|---|
| testuser | testuser@gmail.com | Login allowed |
| blockeduser | blockeduser@block.com | Login blocked |

These tests demonstrate that the blocked domain is dynamically configurable through the Keycloak Admin Console without modifying the source code or rebuilding the provider JAR.

---

## Error Handling

The authenticator includes checks for:

- Missing authenticated users.
- Missing or empty email addresses.
- Missing authenticator configuration.
- Invalid blocked-domain configuration.
- Unexpected runtime exceptions.

If required information or configuration is unavailable or invalid, authentication fails safely.

Unexpected exceptions are recorded using Java logging.

### Custom Error Message

The Persian error message is defined in:

```text
themes/custom-email-theme/login/messages/messages_fa.properties
```

Message key:

```properties
emailDomainBlocked=ورود با ایمیل این دامنه مجاز نیست.
```

The same Persian message is currently defined in the English messages file as well.

---

## Troubleshooting

### Provider Not Visible in Keycloak

- Make sure Maven completed the build successfully.
- Verify that the JAR exists in the `target` directory.
- Check the provider volume mapping in `docker-compose.yml`.
- Recreate the Keycloak container.
- Check the Keycloak startup logs.

### Custom Theme Not Visible

- Verify the theme directory structure.
- Make sure the theme is mounted into the Keycloak container.
- Check the Login theme selection under Realm settings → Themes.

### Users Are Not Being Blocked

- Verify that the custom Browser Flow is bound to the realm.
- Make sure the `Email Domain Blocker` execution is set to `Required`.
- Check the configured blocked domain.
- Verify the email address stored in the user's Keycloak profile.

### Keycloak Container Is Not Running

Check the container status:

```bash
docker compose ps
```

Inspect the logs:

```bash
docker compose logs --tail=100 keycloak
```

---

## Technical Notes

- `EmailDomainAuthenticator` implements Keycloak's `Authenticator` interface.
- `EmailDomainAuthenticatorFactory` implements `AuthenticatorFactory`.
- `ProviderConfigProperty` exposes the blocked-domain configuration in the Admin Console.
- The authenticator reads its configuration through `AuthenticationFlowContext`.
- The provider is registered through the Java Service Provider Interface (SPI).
- The provider is packaged as a JAR using Maven.
- Docker Compose mounts the provider and custom theme into the Keycloak container.
- A Docker named volume is used to persist Keycloak data.
- The authenticator uses case-insensitive domain comparison and validates the configured domain before processing the login.

---

## License

This project was developed as a custom Keycloak authenticator implementation.
