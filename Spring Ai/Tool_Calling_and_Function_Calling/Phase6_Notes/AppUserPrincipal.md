Great question! `AppUserPrincipal` is **not a built-in Spring Security class**. It is a custom Java class that we create in our application to represent the currently authenticated user.

In our Banking AI Assistant, we use it to obtain the logged-in user's ID safely, rather than trusting a user ID supplied in the chat message.

Let's build it step by step using Spring Boot and Spring Security.

# **1. What is&#x20;**`AppUserPrincipal`**?**

When a user logs in, Spring Security authenticates their credentials and stores the authenticated user's information in the `SecurityContext`.

The authenticated principal represents the identity of that user.

For example, after Student A logs in, we might have:

```plaintext
User ID: USER001
Username: studentA
Role: ROLE_USER
```

Our custom `AppUserPrincipal` will hold this information.

## **2. Create the&#x20;**`AppUserPrincipal`**&#x20;class**

Create this Java class:

`AppUserPrincipal.java`

```java
package com.example.banking.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class AppUserPrincipal implements UserDetails {

    private final String userId;
    private final String username;
    private final String password;
    private final Collection<? extends GrantedAuthority> authorities;

    public AppUserPrincipal(
            String userId,
            String username,
            String password,
            Collection<? extends GrantedAuthority> authorities) {

        this.userId = userId;
        this.username = username;
        this.password = password;
        this.authorities = authorities;
    }

    public String getUserId() {
        return userId;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}
```

### **Let's understand the important parts**

**Why&#x20;**`implements UserDetails`**?**

Spring Security uses the `UserDetails` interface to represent an authenticated user.

By implementing it, we tell Spring Security how to obtain:

- Username
- Password
- Authorities (roles and permissions)
- Account status

**Why did we create&#x20;**`userId`**&#x20;separately?**

Because Spring Security's `UserDetails` interface provides `getUsername()`, but it doesn't define a `getUserId()` method.

Our application needs the actual database user ID to check account ownership.

Therefore, we add:

```java
public String getUserId() {
    return userId;
}
```

This is our custom functionality.

## **3. Configure Spring Security**

First, add the Spring Security dependency to your `pom.xml`:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

For this learning example, we'll use an in-memory user so you can understand the authentication process without needing to create a user database first.

`SecurityConfig.java`

```java
package com.example.banking.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(
            PasswordEncoder passwordEncoder) {

        AppUserPrincipal student = new AppUserPrincipal(
                "USER001",
                "studentA",
                passwordEncoder.encode("password123"),
                List.of(new SimpleGrantedAuthority("ROLE_USER"))
        );

        return new InMemoryUserDetailsManager(student);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/banking/**").authenticated()
                .anyRequest().permitAll()
            )
            .httpBasic(basic -> {});

        return http.build();
    }
}
```

**What does this configuration do?**

1. `PasswordEncoder` hashes the password.
2. `UserDetailsService` provides user details to Spring Security.
3. `InMemoryUserDetailsManager` stores our demo user in memory.
4. `SecurityFilterChain` protects the banking endpoints.
5. HTTP Basic authentication is enabled for this example.

Our demo user is:

| Property | Value         |
| -------- | ------------- |
| User ID  | `USER001`     |
| Username | `studentA`    |
| Password | `password123` |
| Role     | `ROLE_USER`   |

This is a demonstration configuration, not a production login system. For production, use a database-backed UserDetailsService or an appropriate JWT/OAuth2 authentication setup. Keep CSRF protection enabled where browser-based authentication requires it.

## **4. Use&#x20;**`@AuthenticationPrincipal`**&#x20;in your controller**

Now comes the interesting part!

`BankingController.java`

```java
package com.example.banking.controller;

import com.example.banking.security.AppUserPrincipal;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/banking")
public class BankingController {

    @GetMapping("/me")
    public String getCurrentUser(
            @AuthenticationPrincipal AppUserPrincipal principal) {

        return "Authenticated User ID: "
                + principal.getUserId()
                + ", Username: "
                + principal.getUsername();
    }
}
```

When Spring Security successfully authenticates `studentA`, Spring MVC can automatically inject the authenticated principal into the controller parameter.

`@AuthenticationPrincipal` retrieves the current `Authentication.getPrincipal()` object and supplies it to your method.&#x20;

[image](https://www.google.com/s2/favicons?domain=https://docs.spring.io\&sz=32)

Home+1



### **Expected output**

Make an authenticated GET request:

```http
GET /api/banking/me
```

Using the demo credentials:

```plaintext
Username: studentA
Password: password123
```

Expected response:

```plaintext
Authenticated User ID: USER001, Username: studentA
```

## **5. How does the complete process work?**

![AppUserPrincipal Fig1](../Phase6_Images/security-flow.svg)

This is how we obtain a trusted user identity for our Spring AI ToolContext.

## **6. How would we use PostgreSQL instead of in-memory users?**

In your actual platform, users will be stored in PostgreSQL.

The architecture would look like this:

```plaintext
Login request
     |
     v
UserDetailsService
     |
     v
UserRepository
     |
     v
PostgreSQL
     |
     v
AppUserPrincipal
     |
     v
Spring Security
```

You would implement `UserDetailsService` and load the user from your repository:

```java
@Service
public class AppUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    public AppUserDetailsService(
            UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {

        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "User not found"
                        )
                );

        return new AppUserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                List.of(
                    new SimpleGrantedAuthority(
                        "ROLE_USER"
                    )
                )
        );
    }
}
```

Here, `AppUser` is your database entity and `UserRepository` is your Spring Data JPA repository. Adjust the ID type and role mapping to match your actual database model.

## **7. Connect this to our Spring AI ToolContext**

Now you understand where this code comes from:

```java
@AuthenticationPrincipal AppUserPrincipal principal
```

And why we can safely do:

```java
String authenticatedUserId = principal.getUserId();
```

We can then pass that ID to our Spring AI service:

```java
.toolContext(Map.of(
    "authenticatedUserId", authenticatedUserId
))
```

The LLM supplies the account ID it wants to access, but the application supplies the authenticated user's ID.

The tool checks whether the account belongs to that user.

**That's the security boundary we wanted!**

For further reading:

- [Spring Security — Authentication Architecture](https://docs.spring.io/spring-security/reference/servlet/authentication/architecture.html?utm_source=chatgpt.com)
- [Spring Security — @AuthenticationPrincipal](https://docs.spring.io/spring-security/reference/servlet/integrations/mvc.html?utm_source=chatgpt.com)
- [UserDetails and UserDetailsService concepts](https://docs.spring.io/spring-security/site/docs/4.2.20.RELEASE/reference/htmlsingle/?utm_source=chatgpt.com)

**Quick understanding check:** Before we return to Lesson 6.9's MCQ, tell me one thing:

