# 🔐 Hướng Dẫn Implement Authentication Module Từ Đầu

## Mục Lục
1. [Tổng Quan Kiến Trúc](#1-tổng-quan-kiến-trúc)
2. [Setup Project & Dependencies](#2-setup-project--dependencies)
3. [Entity & Database](#3-entity--database)
4. [Security Core - JWT](#4-security-core---jwt)
5. [Authentication Service](#5-authentication-service)
6. [Auth Controller & DTOs](#6-auth-controller--dtos)
7. [Security Config](#7-security-config)
8. [Refresh Token](#8-refresh-token)
9. [Token Blacklist (Redis)](#9-token-blacklist-redis)
10. [Rate Limiting](#10-rate-limiting)
11. [Account Lockout](#11-account-lockout)
12. [Email Verification & Password Reset](#12-email-verification--password-reset)
13. [OAuth2 Social Login (Google & GitHub)](#13-oauth2-social-login-google--github)
14. [Testing](#14-testing)
15. [Design Patterns Được Sử Dụng](#15-design-patterns-được-sử-dụng)
16. [Checklist Bảo Mật](#16-checklist-bảo-mật)
17. [Cách Setup & Chạy](#17-cách-setup--chạy)

---

## 1. Tổng Quan Kiến Trúc

```
┌─────────────────────────────────────────────────────────┐
│                    CLIENT (React/Next.js)                │
│  ┌──────────┐  ┌──────────────┐  ┌──────────────────┐  │
│  │ Login/   │  │  OAuth2 Flow │  │  JWT in Header   │  │
│  │ Register │  │  Google/GitHub│  │  Authorization:  │  │
│  │ Form     │  │              │  │  Bearer <token>  │  │
│  └────┬─────┘  └──────┬───────┘  └────────┬─────────┘  │
└───────┼───────────────┼────────────────────┼────────────┘
        │               │                    │
        ▼               ▼                    ▼
┌─────────────────────────────────────────────────────────┐
│                 SPRING BOOT BACKEND                      │
│                                                          │
│  ┌──────────────────────────────────────────────────┐   │
│  │              Security Filter Chain                │   │
│  │  ┌─────────────┐  ┌────────────────────────────┐ │   │
│  │  │ Rate Limit  │→ │ JWT Authentication Filter  │ │   │
│  │  │ Interceptor │  │ (extract → validate →      │ │   │
│  │  │ (Redis)     │  │  check blacklist → auth)   │ │   │
│  │  └─────────────┘  └────────────────────────────┘ │   │
│  └──────────────────────────────────────────────────┘   │
│                                                          │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  │
│  │ AuthController│  │ AuthService  │  │ OAuth2 User  │  │
│  │ (REST API)   │  │ (Business)   │  │ Service      │  │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘  │
│         │                  │                  │          │
│  ┌──────▼──────────────────▼──────────────────▼──────┐  │
│  │                DATA LAYER                          │  │
│  │  ┌──────────┐  ┌───────────┐  ┌────────────────┐ │  │
│  │  │PostgreSQL│  │   Redis   │  │  Email Service │ │  │
│  │  │ (Users,  │  │ (Tokens,  │  │  (Verification,│ │  │
│  │  │ Refresh) │  │ Rate Limit│  │  Password Reset)│ │  │
│  │  └──────────┘  └───────────┘  └────────────────┘ │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

### Tech Stack
- **Java 21** + **Spring Boot 3.2.3**
- **Spring Security 6** (SecurityFilterChain API mới)
- **JJWT 0.12.5** (JWT generation/validation)
- **PostgreSQL** (User data)
- **Redis** (Token blacklist, rate limiting, temporary tokens)
- **BCrypt-12** (Password hashing)
- **Spring OAuth2 Client** (Google, GitHub social login)

---

## 2. Setup Project & Dependencies

### 2.1 Tạo Project
Vào [start.spring.io](https://start.spring.io) chọn:
- Java 21, Spring Boot 3.2.x, Maven
- Dependencies: Web, Security, Data JPA, Validation, Mail, Data Redis, OAuth2 Client

### 2.2 Thêm Dependencies Vào `pom.xml`

```xml
<!-- Spring Security -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>

<!-- OAuth2 Client (Google, GitHub) -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-oauth2-client</artifactId>
</dependency>

<!-- JWT (JJWT) -->
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-api</artifactId>
    <version>0.12.5</version>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-impl</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>
<dependency>
    <groupId>io.jsonwebtoken</groupId>
    <artifactId>jjwt-jackson</artifactId>
    <version>0.12.5</version>
    <scope>runtime</scope>
</dependency>

<!-- Redis -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>

<!-- Mail -->
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-mail</artifactId>
</dependency>

<!-- Database -->
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>

<!-- Lombok -->
<dependency>
    <groupId>org.projectlombok</groupId>
    <artifactId>lombok</artifactId>
    <optional>true</optional>
</dependency>
```

### 2.3 `application.yml` Cơ Bản

```yaml
server:
  port: 8081

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/ecommerce
    username: postgres
    password: postgres
  jpa:
    hibernate:
      ddl-auto: update
    open-in-view: false
  data:
    redis:
      host: localhost
      port: 6379
  mail:
    host: smtp.gmail.com
    port: 587
    username: ${MAIL_USERNAME}
    password: ${MAIL_PASSWORD}
    properties:
      mail.smtp.auth: true
      mail.smtp.starttls.enable: true
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: ${GOOGLE_CLIENT_ID}
            client-secret: ${GOOGLE_CLIENT_SECRET}
            scope: email, profile
            redirect-uri: "{baseUrl}/login/oauth2/code/{registrationId}"
          github:
            client-id: ${GITHUB_CLIENT_ID}
            client-secret: ${GITHUB_CLIENT_SECRET}
            scope: user:email, read:user
            redirect-uri: "{baseUrl}/login/oauth2/code/{registrationId}"
        provider:
          github:
            authorization-uri: https://github.com/login/oauth/authorize
            token-uri: https://github.com/login/oauth/access_token
            user-info-uri: https://api.github.com/user
            user-name-attribute: id

jwt:
  secret: ${JWT_SECRET:myVeryLongSecretKeyForJWTTokenGeneration256BitsLong2024}
  access-token-expiration: 900000    # 15 phút
  refresh-token-expiration: 604800000 # 7 ngày

app:
  cors:
    allowed-origins: http://localhost:3000
  frontend-url: http://localhost:3000
  oauth2:
    authorized-redirect-uri: http://localhost:3000/oauth2/redirect
```

---

## 3. Entity & Database

### 3.1 BaseEntity (Audit Fields)
```java
@MappedSuperclass
@Getter @Setter
public abstract class BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
    private Boolean isDeleted = false;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
```

### 3.2 AuthProvider Enum
```java
public enum AuthProvider {
    LOCAL,    // Đăng ký bằng email/password
    GOOGLE,   // Google OAuth2
    GITHUB,   // GitHub OAuth2
    FACEBOOK  // Dự trữ cho tương lai
}
```

### 3.3 Role Enum
```java
public enum Role {
    ROLE_CUSTOMER,
    ROLE_SELLER,
    ROLE_ADMIN,
    ROLE_SUPER_ADMIN
}
```

### 3.4 User Entity
```java
@Entity
@Table(name = "users", indexes = {
    @Index(name = "idx_user_email", columnList = "email", unique = true)
})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User extends BaseEntity {

    @Column(nullable = false, unique = true)
    private String email;

    private String password;  // NULL cho OAuth2 users

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    private String phone;
    private String avatarUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuthProvider authProvider;  // LOCAL, GOOGLE, GITHUB

    private String providerId;  // ID từ OAuth2 provider

    @Builder.Default
    private Boolean isEmailVerified = false;

    @Builder.Default
    private Boolean isActive = true;

    @Builder.Default
    private Boolean isLocked = false;

    @Builder.Default
    private Integer failedLoginAttempts = 0;

    private LocalDateTime lockTime;
    private LocalDateTime lastLoginAt;
    private String lastLoginIp;

    @Builder.Default
    private Boolean twoFactorEnabled = false;
    private String twoFactorSecret;

    public String getFullName() {
        return firstName + " " + lastName;
    }
}
```

> **Quan trọng**: `password` có thể NULL — OAuth2 users không có password!

### 3.5 RefreshToken Entity
```java
@Entity
@Table(name = "refresh_tokens")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, unique = true)
    private String token;

    @Column(nullable = false)
    private LocalDateTime expiryDate;

    private Boolean revoked = false;
}
```

### 3.6 UserRepository
```java
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    Optional<User> findByEmail(String email);
    Optional<User> findByEmailAndIsDeletedFalse(String email);
    Optional<User> findByIdAndIsDeletedFalse(UUID id);
    Optional<User> findByAuthProviderAndProviderId(AuthProvider provider, String providerId);
    boolean existsByEmail(String email);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE User u SET u.failedLoginAttempts = :attempts WHERE u.id = :userId")
    void updateFailedLoginAttempts(@Param("userId") UUID userId, @Param("attempts") int attempts);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE User u SET u.isLocked = true, u.lockTime = :lockTime WHERE u.id = :userId")
    void lockUser(@Param("userId") UUID userId, @Param("lockTime") LocalDateTime lockTime);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE User u SET u.isLocked = false, u.failedLoginAttempts = 0, u.lockTime = null WHERE u.id = :userId")
    void unlockUser(@Param("userId") UUID userId);

    @Modifying(clearAutomatically = true)
    @Query("UPDATE User u SET u.lastLoginAt = :loginTime, u.lastLoginIp = :ip WHERE u.id = :userId")
    void updateLoginInfo(@Param("userId") UUID userId, @Param("loginTime") LocalDateTime loginTime, @Param("ip") String ip);
}
```

---

## 4. Security Core - JWT

### 4.1 JwtTokenProvider
> **Pattern**: Utility/Service Pattern — tập trung toàn bộ JWT logic tại 1 class.

```java
@Slf4j
@Component
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.access-token-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(jwtSecret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    // Tạo access token từ Authentication (sau login)
    public String generateAccessToken(Authentication authentication) {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
        return generateAccessToken(userPrincipal.getId(), userPrincipal.getEmail(),
                                   userPrincipal.getRole().name());
    }

    // Tạo access token từ user info (cho refresh token, OAuth2)
    public String generateAccessToken(UUID userId, String email, String role) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpiration);

        return Jwts.builder()
            .subject(userId.toString())      // UserID làm subject
            .claim("email", email)            // Custom claims
            .claim("role", role)
            .issuedAt(now)
            .expiration(expiryDate)
            .signWith(getSigningKey())        // HMAC-SHA signing
            .compact();
    }

    public UUID getUserIdFromToken(String token) {
        Claims claims = Jwts.parser()
            .verifyWith(getSigningKey())
            .build()
            .parseSignedClaims(token)
            .getPayload();
        return UUID.fromString(claims.getSubject());
    }

    public boolean validateToken(String authToken) {
        try {
            Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(authToken);
            return true;
        } catch (SecurityException | MalformedJwtException ex) {
            log.error("Invalid JWT token");
        } catch (ExpiredJwtException ex) {
            log.error("Expired JWT token");
        } catch (UnsupportedJwtException ex) {
            log.error("Unsupported JWT token");
        }
        return false;
    }

    // Lấy thời gian còn lại (cho blacklist TTL)
    public long getRemainingExpiration(String token) {
        try {
            Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
            return Math.max(claims.getExpiration().getTime() - System.currentTimeMillis(), 0);
        } catch (Exception e) {
            return accessTokenExpiration;
        }
    }
}
```

### 4.2 UserPrincipal (Adapter Pattern)
> **Pattern**: Adapter — chuyển đổi User entity sang Spring Security UserDetails.

```java
@Getter @AllArgsConstructor @Builder
public class UserPrincipal implements UserDetails {

    private UUID id;
    private String email;
    private String password;
    private String firstName;
    private String lastName;
    private Role role;
    private Boolean isActive;
    private Boolean isLocked;
    private Collection<? extends GrantedAuthority> authorities;

    public static UserPrincipal create(User user) {
        List<GrantedAuthority> authorities = List.of(
            new SimpleGrantedAuthority(user.getRole().name())
        );
        return UserPrincipal.builder()
            .id(user.getId())
            .email(user.getEmail())
            .password(user.getPassword())
            .firstName(user.getFirstName())
            .lastName(user.getLastName())
            .role(user.getRole())
            .isActive(user.getIsActive())
            .isLocked(user.getIsLocked())
            .authorities(authorities)
            .build();
    }

    @Override
    public String getUsername() { return email; }

    @Override
    public boolean isAccountNonLocked() { return !isLocked; }

    @Override
    public boolean isEnabled() { return isActive; }
}
```

### 4.3 CustomUserDetailsService
```java
@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmailAndIsDeletedFalse(email)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));
        return UserPrincipal.create(user);
    }

    @Transactional(readOnly = true)
    public UserDetails loadUserById(UUID id) {
        User user = userRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + id));
        return UserPrincipal.create(user);
    }
}
```

### 4.4 JwtAuthenticationFilter (Chain of Responsibility)
> **Pattern**: Chain of Responsibility (Filter Chain) — mỗi request đi qua filter này.

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtTokenProvider tokenProvider;
    private final CustomUserDetailsService userDetailsService;
    private final TokenBlacklistService tokenBlacklistService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        try {
            String jwt = getJwtFromRequest(request);  // 1. Extract token

            if (jwt != null && tokenProvider.validateToken(jwt)) {  // 2. Validate
                // 3. Check blacklist
                if (tokenBlacklistService.isTokenBlacklisted(jwt)) {
                    log.debug("Token is blacklisted");
                    filterChain.doFilter(request, response);
                    return;
                }

                // 4. Load user & set context
                UUID userId = tokenProvider.getUserIdFromToken(jwt);
                UserDetails userDetails = userDetailsService.loadUserById(userId);

                UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            log.error("Could not set user authentication: {}", ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }

    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}
```

**Flow khi một request tới:**
```
Request → RateLimitInterceptor → JwtAuthenticationFilter → SecurityConfig rules → Controller
           ↓                       ↓
     Check Redis counter      Extract JWT from header
     (10 req/60s limit)       ↓
                              Validate JWT signature
                              ↓
                              Check if blacklisted (Redis)
                              ↓
                              Load UserDetails from DB
                              ↓
                              Set SecurityContext
```

---

## 5. Authentication Service

### 5.1 AuthService — Core Business Logic
> **Pattern**: Service Layer — tách biệt business logic khỏi controller.

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCK_DURATION_MINUTES = 30;
    private static final String PASSWORD_RESET_PREFIX = "password_reset:";
    private static final String EMAIL_VERIFY_PREFIX = "email_verify:";

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final TokenBlacklistService tokenBlacklistService;
    private final EmailService emailService;
    private final RedisTemplate<String, Object> redisTemplate;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    // ─── REGISTER ───────────────────────────────────────
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        // 1. Check trùng email
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered");
        }

        // 2. Tạo user mới
        User user = User.builder()
            .email(request.getEmail().toLowerCase().trim())
            .password(passwordEncoder.encode(request.getPassword()))  // BCrypt-12
            .firstName(request.getFirstName().trim())
            .lastName(request.getLastName().trim())
            .role(Role.ROLE_CUSTOMER)
            .authProvider(AuthProvider.LOCAL)
            .isEmailVerified(false)
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .build();

        user = userRepository.save(user);

        // 3. Gửi email verification
        sendVerificationEmail(user);

        // 4. Tạo tokens
        String accessToken = tokenProvider.generateAccessToken(
            user.getId(), user.getEmail(), user.getRole().name());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

        return AuthResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken.getToken())
            .tokenType("Bearer")
            .expiresIn(tokenProvider.getAccessTokenExpiration())
            .user(mapToUserResponse(user))
            .build();
    }

    // ─── LOGIN ──────────────────────────────────────────
    @Transactional
    public AuthResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        User existingUser = userRepository.findByEmailAndIsDeletedFalse(request.getEmail()).orElse(null);

        // Check lock & auto-unlock
        if (existingUser != null && existingUser.getIsLocked()) {
            if (existingUser.getLockTime() != null
                && existingUser.getLockTime().plusMinutes(LOCK_DURATION_MINUTES).isBefore(LocalDateTime.now())) {
                userRepository.unlockUser(existingUser.getId());
            } else {
                throw new LockedException("Account is locked. Try again after " + LOCK_DURATION_MINUTES + " minutes.");
            }
        }

        try {
            // Spring Security authentication
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
            User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

            // Reset failed attempts
            if (user.getFailedLoginAttempts() > 0) {
                userRepository.updateFailedLoginAttempts(user.getId(), 0);
            }

            // Track login info
            String ipAddress = getClientIp(httpRequest);
            userRepository.updateLoginInfo(user.getId(), LocalDateTime.now(), ipAddress);

            // Generate tokens
            String accessToken = tokenProvider.generateAccessToken(authentication);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId());

            return AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken.getToken())
                .tokenType("Bearer")
                .expiresIn(tokenProvider.getAccessTokenExpiration())
                .user(mapToUserResponse(user))
                .build();

        } catch (BadCredentialsException ex) {
            handleFailedLogin(existingUser);  // Tăng failed counter
            throw ex;
        }
    }

    // ─── LOGOUT ─────────────────────────────────────────
    @Transactional
    public void logout(String accessToken, String refreshToken) {
        // Blacklist access token trong Redis (TTL = thời gian còn lại)
        long remainingMs = tokenProvider.getRemainingExpiration(accessToken);
        if (remainingMs > 0) {
            tokenBlacklistService.blacklistToken(accessToken, remainingMs);
        }
        // Revoke refresh token
        refreshTokenService.revokeToken(refreshToken);
        SecurityContextHolder.clearContext();
    }

    // ─── FORGOT / RESET PASSWORD ────────────────────────
    public void forgotPassword(String email) {
        userRepository.findByEmailAndIsDeletedFalse(email).ifPresent(user -> {
            String token = UUID.randomUUID().toString();
            redisTemplate.opsForValue().set(
                PASSWORD_RESET_PREFIX + token,
                user.getId().toString(),
                60, TimeUnit.MINUTES  // TTL 60 phút
            );
            String resetLink = frontendUrl + "/reset-password?token=" + token;
            emailService.sendEmail(user.getEmail(), "Password Reset", "Link: " + resetLink);
        });
        // Luôn return success (tránh email enumeration)
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) {
        String key = PASSWORD_RESET_PREFIX + request.getToken();
        Object userIdObj = redisTemplate.opsForValue().get(key);
        if (userIdObj == null) throw new BadRequestException("Invalid/expired token");

        User user = userRepository.findByIdAndIsDeletedFalse(UUID.fromString(userIdObj.toString()))
            .orElseThrow(() -> new BadRequestException("Invalid token"));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        redisTemplate.delete(key);
        refreshTokenService.revokeAllUserTokens(user.getId());  // Force re-login
    }

    // ─── EMAIL VERIFICATION ─────────────────────────────
    public void sendVerificationEmail(User user) {
        String token = UUID.randomUUID().toString();
        redisTemplate.opsForValue().set(
            EMAIL_VERIFY_PREFIX + token,
            user.getId().toString(),
            24, TimeUnit.HOURS
        );
        String verifyLink = frontendUrl + "/verify-email?token=" + token;
        emailService.sendEmail(user.getEmail(), "Verify Email", "Link: " + verifyLink);
    }

    @Transactional
    public void verifyEmail(String token) {
        String key = EMAIL_VERIFY_PREFIX + token;
        Object userIdObj = redisTemplate.opsForValue().get(key);
        if (userIdObj == null) throw new BadRequestException("Invalid/expired verification token");

        User user = userRepository.findByIdAndIsDeletedFalse(UUID.fromString(userIdObj.toString()))
            .orElseThrow(() -> new BadRequestException("Invalid token"));

        user.setIsEmailVerified(true);
        userRepository.save(user);
        redisTemplate.delete(key);
    }

    // ─── HELPERS ────────────────────────────────────────
    private void handleFailedLogin(User user) {
        if (user == null) return;
        int newAttempts = user.getFailedLoginAttempts() + 1;
        if (newAttempts >= MAX_FAILED_ATTEMPTS) {
            userRepository.lockUser(user.getId(), LocalDateTime.now());
            log.warn("Account locked: {} after {} attempts", user.getEmail(), newAttempts);
        } else {
            userRepository.updateFailedLoginAttempts(user.getId(), newAttempts);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        return (xff != null && !xff.isEmpty()) ? xff.split(",")[0].trim() : request.getRemoteAddr();
    }
}
```

---

## 6. Auth Controller & DTOs

### 6.1 DTOs

**RegisterRequest:**
```java
@Data
public class RegisterRequest {
    @NotBlank
    @Email
    private String email;

    @NotBlank
    @Pattern(regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$",
             message = "Password must have 8+ chars, 1 uppercase, 1 lowercase, 1 digit, 1 special char")
    private String password;

    @NotBlank private String firstName;
    @NotBlank private String lastName;
    private String phone;
}
```

**LoginRequest:**
```java
@Data
public class LoginRequest {
    @NotBlank @Email
    private String email;
    @NotBlank
    private String password;
}
```

**AuthResponse:**
```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private Long expiresIn;
    private UserResponse user;
}
```

**ApiResponse<T> (Generic wrapper):**
```java
@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;

    public static <T> ApiResponse<T> success(String message, T data) {
        return ApiResponse.<T>builder()
            .success(true).message(message).data(data).build();
    }

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
            .success(false).message(message).build();
    }
}
```

### 6.2 AuthController
```java
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.success("Registration successful", authService.register(request)));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request,
                                                           HttpServletRequest httpRequest) {
        return ResponseEntity.ok(ApiResponse.success("Login successful",
            authService.login(request, httpRequest)));
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<ApiResponse<AuthResponse>> refreshToken(@Valid @RequestBody RefreshTokenRequest request) {
        return ResponseEntity.ok(ApiResponse.success("Token refreshed",
            authService.refreshToken(request)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String authHeader,
                                                     @Valid @RequestBody LogoutRequest request) {
        String accessToken = authHeader.replace("Bearer ", "");
        authService.logout(accessToken, request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Logged out", null));
    }

    @PostMapping("/logout-all")
    public ResponseEntity<ApiResponse<Void>> logoutAll(@RequestHeader("Authorization") String authHeader,
                                                        @CurrentUser UserPrincipal principal) {
        String accessToken = authHeader.replace("Bearer ", "");
        authService.logoutAll(accessToken, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Logged out from all devices", null));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<Void>> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        authService.forgotPassword(request.getEmail());
        return ResponseEntity.ok(ApiResponse.success("If email exists, reset link sent", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(ApiResponse.success("Password reset successful", null));
    }

    @GetMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@RequestParam String token) {
        authService.verifyEmail(token);
        return ResponseEntity.ok(ApiResponse.success("Email verified", null));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse<Void>> resendVerification(@RequestParam String email) {
        authService.resendVerificationEmail(email);
        return ResponseEntity.ok(ApiResponse.success("Verification email resent", null));
    }
}
```

---

## 7. Security Config

> **Quan trọng nhất** — đây là trung tâm điều khiển toàn bộ security.

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint unauthorizedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final UserDetailsService userDetailsService;
    // OAuth2 components
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2AuthenticationSuccessHandler oAuth2SuccessHandler;
    private final OAuth2AuthenticationFailureHandler oAuth2FailureHandler;
    private final HttpCookieOAuth2AuthorizationRequestRepository cookieAuthRepo;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 1. CORS
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            // 2. Disable CSRF (stateless JWT)
            .csrf(AbstractHttpConfigurer::disable)
            // 3. Security Headers
            .headers(headers -> headers
                .contentTypeOptions(cto -> {})
                .frameOptions(fo -> fo.deny())
                .httpStrictTransportSecurity(hsts -> hsts.includeSubDomains(true).maxAgeInSeconds(31536000))
            )
            // 4. Exception handling
            .exceptionHandling(ex -> ex.authenticationEntryPoint(unauthorizedHandler))
            // 5. Stateless sessions
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 6. Authorization rules
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/v1/auth/**").permitAll()
                .requestMatchers("/oauth2/**", "/login/oauth2/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/v1/products/**").permitAll()
                .requestMatchers("/api/v1/admin/**").hasAnyRole("ADMIN", "SUPER_ADMIN")
                .anyRequest().authenticated()
            )
            // 7. OAuth2 Login
            .oauth2Login(oauth2 -> oauth2
                .authorizationEndpoint(auth -> auth
                    .baseUri("/oauth2/authorize")
                    .authorizationRequestRepository(cookieAuthRepo))
                .redirectionEndpoint(redir -> redir
                    .baseUri("/login/oauth2/code/*"))
                .userInfoEndpoint(userInfo -> userInfo
                    .userService(customOAuth2UserService))
                .successHandler(oAuth2SuccessHandler)
                .failureHandler(oAuth2FailureHandler)
            );

        // 8. Add JWT filter before UsernamePasswordAuthenticationFilter
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);  // Strength 12
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
```

---

## 8. Refresh Token

### Flow:
```
1. Login → nhận accessToken (15 phút) + refreshToken (7 ngày)
2. Access token hết hạn → gọi POST /auth/refresh-token
3. Server validate refresh token → tạo access token mới
4. Logout → revoke refresh token + blacklist access token
```

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    @Value("${jwt.refresh-token-expiration}")
    private long refreshTokenExpiration;

    private final RefreshTokenRepository refreshTokenRepository;
    private final UserRepository userRepository;

    @Transactional
    public RefreshToken createRefreshToken(UUID userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        RefreshToken refreshToken = RefreshToken.builder()
            .user(user)
            .token(UUID.randomUUID().toString())
            .expiryDate(LocalDateTime.now().plusSeconds(refreshTokenExpiration / 1000))
            .revoked(false)
            .build();

        return refreshTokenRepository.save(refreshToken);
    }

    public void verifyExpiration(RefreshToken token) {
        if (token.getRevoked() || token.getExpiryDate().isBefore(LocalDateTime.now())) {
            refreshTokenRepository.delete(token);
            throw new BadRequestException("Refresh token expired. Please login again.");
        }
    }

    @Transactional
    public void revokeToken(String token) {
        refreshTokenRepository.findByToken(token).ifPresent(rt -> {
            rt.setRevoked(true);
            refreshTokenRepository.save(rt);
        });
    }

    @Transactional
    public void revokeAllUserTokens(UUID userId) {
        refreshTokenRepository.revokeAllByUserId(userId);
    }
}
```

---

## 9. Token Blacklist (Redis)

> **Mục đích**: Khi logout, access token vẫn valid theo JWT (stateless). Ta cần blacklist nó trong Redis.

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private static final String BLACKLIST_PREFIX = "token:blacklist:";
    private final RedisTemplate<String, Object> redisTemplate;

    public void blacklistToken(String token, long remainingMilliseconds) {
        String key = BLACKLIST_PREFIX + token;
        redisTemplate.opsForValue().set(key, "blacklisted", remainingMilliseconds, TimeUnit.MILLISECONDS);
        log.debug("Token blacklisted, TTL: {}ms", remainingMilliseconds);
    }

    public boolean isTokenBlacklisted(String token) {
        String key = BLACKLIST_PREFIX + token;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }
}
```

**Tại sao dùng Redis?**
- Nhanh (O(1) lookup)
- Tự động xóa token hết hạn (TTL)
- Shared across multiple server instances

---

## 10. Rate Limiting

> **Pattern**: Interceptor Pattern — chặn request trước khi tới controller.

```java
@Slf4j
@Component
@RequiredArgsConstructor
public class RateLimitInterceptor implements HandlerInterceptor {

    private static final int MAX_AUTH_REQUESTS = 10;
    private static final int WINDOW_SECONDS = 60;
    private static final String RATE_LIMIT_PREFIX = "rate_limit:auth:";

    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response,
                            Object handler) throws IOException {
        String clientIp = getClientIp(request);
        String key = RATE_LIMIT_PREFIX + clientIp;

        Long count = redisTemplate.opsForValue().increment(key);
        if (count != null && count == 1) {
            redisTemplate.expire(key, WINDOW_SECONDS, TimeUnit.SECONDS);
        }

        if (count != null && count > MAX_AUTH_REQUESTS) {
            response.setStatus(429);  // Too Many Requests
            response.setContentType("application/json");
            response.getWriter().write("{\"success\":false,\"message\":\"Too many requests. Try again later.\"}");
            return false;
        }

        return true;
    }
}
```

**Đăng ký trong WebMvcConfig:**
```java
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {
    private final RateLimitInterceptor rateLimitInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(rateLimitInterceptor)
            .addPathPatterns("/api/v1/auth/**");
    }
}
```

---

## 11. Account Lockout

Nằm trong `AuthService.login()`:

```
Login attempt → Check if locked → Try authenticate
                      ↓                    ↓
              Locked? Check thời gian    Success? Reset counter
              > 30 phút → Auto unlock   Fail? Increment counter
              < 30 phút → Throw error         ≥ 5? Lock account
```

Logic:
- **5 lần sai** → Khóa tài khoản 30 phút
- Auto-unlock khi thời gian lock > 30 phút
- Login thành công → reset counter về 0
- Sử dụng `@Modifying` queries để atomic update

---

## 12. Email Verification & Password Reset

### Flow Email Verification:
```
Register → Tạo random UUID token → Lưu vào Redis (TTL 24h)
                                  → Gửi email chứa link
User click link → GET /verify-email?token=xxx
                → Lookup Redis → Đánh dấu isEmailVerified = true
                → Xóa token khỏi Redis
```

### Flow Password Reset:
```
POST /forgot-password {email}
→ Tạo random UUID token → Lưu vào Redis (TTL 60 phút)
                        → Gửi email chứa link
User click link → POST /reset-password {token, newPassword, confirmPassword}
               → Lookup Redis → Đổi password (BCrypt)
               → Xóa token + revoke tất cả refresh tokens
```

> **Bảo mật**: `forgotPassword()` luôn return success — không tiết lộ email tồn tại hay không!

---

## 13. OAuth2 Social Login (Google & GitHub)

### 13.1 Kiến Trúc OAuth2

```
                  BROWSER
                     │
    ┌────────────────┼────────────────┐
    │  1. Click      │                │
    │  "Login with   │                │
    │   Google"      │                │
    └───────┬────────┘                │
            │                         │
            ▼                         │
    GET /oauth2/authorize/google      │
            │                         │
            ▼                         │
    ┌───────────────────────┐         │
    │   Google Consent      │         │
    │   Screen (Lưu state   │         │
    │   vào cookie)         │         │
    └───────┬───────────────┘         │
            │ User cho phép           │
            ▼                         │
    GET /login/oauth2/code/google     │
    ?code=xxx&state=yyy               │
            │                         │
            ▼                         │
    ┌───────────────────────┐         │
    │ CustomOAuth2UserService│        │
    │ 1. Đổi code lấy token │        │
    │ 2. Gọi Google API     │        │
    │    lấy user info      │        │
    │ 3. Tạo/update User    │        │
    └───────┬───────────────┘         │
            │                         │
            ▼                         │
    ┌───────────────────────┐         │
    │ SuccessHandler        │         │
    │ 1. Tạo JWT token      │────────▶│ Redirect to
    │ 2. Tạo refresh token  │         │ frontend/oauth2/redirect
    │ 3. Redirect với token │         │ ?token=xxx&refresh_token=yyy
    │    trong URL          │         │
    └───────────────────────┘         │
                                      │
                              Frontend xử lý:
                              - Lấy token từ URL
                              - Lưu vào localStorage
                              - Redirect to homepage
```

### 13.2 Strategy Pattern — OAuth2UserInfo

> **Pattern**: Strategy — mỗi provider extract user info khác nhau, cùng interface.

```java
// Abstract strategy
public abstract class OAuth2UserInfo {
    protected Map<String, Object> attributes;

    protected OAuth2UserInfo(Map<String, Object> attributes) {
        this.attributes = attributes;
    }

    public abstract String getId();
    public abstract String getName();
    public abstract String getEmail();
    public abstract String getImageUrl();
}

// Google strategy
public class GoogleOAuth2UserInfo extends OAuth2UserInfo {
    @Override public String getId() { return (String) attributes.get("sub"); }
    @Override public String getName() { return (String) attributes.get("name"); }
    @Override public String getEmail() { return (String) attributes.get("email"); }
    @Override public String getImageUrl() { return (String) attributes.get("picture"); }
}

// GitHub strategy
public class GitHubOAuth2UserInfo extends OAuth2UserInfo {
    @Override public String getId() { return String.valueOf(attributes.get("id")); }
    @Override public String getName() {
        String name = (String) attributes.get("name");
        return (name == null || name.isBlank()) ? (String) attributes.get("login") : name;
    }
    @Override public String getEmail() { return (String) attributes.get("email"); }
    @Override public String getImageUrl() { return (String) attributes.get("avatar_url"); }
}

// Factory (chọn strategy)
public class OAuth2UserInfoFactory {
    public static OAuth2UserInfo getOAuth2UserInfo(String registrationId, Map<String, Object> attributes) {
        return switch (AuthProvider.valueOf(registrationId.toUpperCase())) {
            case GOOGLE -> new GoogleOAuth2UserInfo(attributes);
            case GITHUB -> new GitHubOAuth2UserInfo(attributes);
            default -> throw new IllegalArgumentException("Unsupported provider: " + registrationId);
        };
    }
}
```

### 13.3 CustomOAuth2UserService

```java
@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
        OAuth2User oAuth2User = super.loadUser(userRequest);

        String registrationId = userRequest.getClientRegistration().getRegistrationId();
        OAuth2UserInfo userInfo = OAuth2UserInfoFactory.getOAuth2UserInfo(registrationId, oAuth2User.getAttributes());

        if (userInfo.getEmail() == null || userInfo.getEmail().isBlank()) {
            throw new OAuth2AuthenticationException("Email not found from provider");
        }

        AuthProvider provider = AuthProvider.valueOf(registrationId.toUpperCase());
        Optional<User> userOptional = userRepository.findByEmail(userInfo.getEmail());
        User user;

        if (userOptional.isPresent()) {
            user = userOptional.get();
            if (AuthProvider.LOCAL.equals(user.getAuthProvider())) {
                // Cho phép link: local account → OAuth2
                user.setAuthProvider(provider);
                user.setProviderId(userInfo.getId());
                user.setIsEmailVerified(true);
                user = userRepository.save(user);
            } else if (!provider.equals(user.getAuthProvider())) {
                // Đã đăng ký với provider khác → lỗi
                throw new BadRequestException("Email registered with " + user.getAuthProvider());
            } else {
                // Update thông tin (avatar, etc.)
                user = updateExistingUser(user, userInfo);
            }
        } else {
            // Tạo user mới
            user = registerNewUser(provider, userInfo);
        }

        return OAuth2UserPrincipal.create(user, oAuth2User.getAttributes());
    }

    private User registerNewUser(AuthProvider provider, OAuth2UserInfo userInfo) {
        // Parse name
        String fullName = userInfo.getName();
        String firstName = fullName, lastName = "";
        if (fullName != null && fullName.contains(" ")) {
            firstName = fullName.substring(0, fullName.lastIndexOf(' '));
            lastName = fullName.substring(fullName.lastIndexOf(' ') + 1);
        }

        return userRepository.save(User.builder()
            .email(userInfo.getEmail().toLowerCase().trim())
            .firstName(firstName != null ? firstName : "User")
            .lastName(lastName)
            .avatarUrl(userInfo.getImageUrl())
            .authProvider(provider)
            .providerId(userInfo.getId())
            .role(Role.ROLE_CUSTOMER)
            .isEmailVerified(true)  // OAuth2 = email đã verified
            .isActive(true)
            .isLocked(false)
            .failedLoginAttempts(0)
            .build());
    }
}
```

### 13.4 Success Handler — Tạo JWT Sau OAuth2

```java
@Component
@RequiredArgsConstructor
public class OAuth2AuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtTokenProvider tokenProvider;
    private final RefreshTokenService refreshTokenService;
    private final HttpCookieOAuth2AuthorizationRequestRepository authorizationRequestRepository;

    @Value("${app.oauth2.authorized-redirect-uri}")
    private String authorizedRedirectUri;

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();

        // Tạo JWT tokens — CÙNG FLOW với login thường!
        String accessToken = tokenProvider.generateAccessToken(
            userPrincipal.getId(), userPrincipal.getEmail(), userPrincipal.getRole().name());
        RefreshToken refreshToken = refreshTokenService.createRefreshToken(userPrincipal.getId());

        // Redirect về frontend kèm tokens
        String targetUrl = UriComponentsBuilder.fromUriString(authorizedRedirectUri)
            .queryParam("token", accessToken)
            .queryParam("refresh_token", refreshToken.getToken())
            .build().toUriString();

        clearAuthenticationAttributes(request, response);
        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
```

### 13.5 Cookie-based Authorization Request Repository

> **Tại sao dùng cookie?** Vì ta dùng STATELESS session — không có HttpSession để lưu OAuth2 state.

```java
@Component
public class HttpCookieOAuth2AuthorizationRequestRepository
        implements AuthorizationRequestRepository<OAuth2AuthorizationRequest> {

    public static final String COOKIE_NAME = "oauth2_auth_request";
    private static final int COOKIE_EXPIRE_SECONDS = 180;

    @Override
    public OAuth2AuthorizationRequest loadAuthorizationRequest(HttpServletRequest request) {
        // Đọc OAuth2 request từ cookie
        return getCookieValue(request, COOKIE_NAME);
    }

    @Override
    public void saveAuthorizationRequest(OAuth2AuthorizationRequest authRequest,
                                         HttpServletRequest request, HttpServletResponse response) {
        if (authRequest == null) {
            deleteCookie(request, response, COOKIE_NAME);
            return;
        }
        // Serialize OAuth2 request → Base64 → lưu cookie
        addCookie(response, COOKIE_NAME, serialize(authRequest), COOKIE_EXPIRE_SECONDS);
    }

    @Override
    public OAuth2AuthorizationRequest removeAuthorizationRequest(HttpServletRequest request,
                                                                  HttpServletResponse response) {
        OAuth2AuthorizationRequest authRequest = loadAuthorizationRequest(request);
        deleteCookie(request, response, COOKIE_NAME);
        return authRequest;
    }
}
```

### 13.6 Setup Google OAuth2 Credentials

1. Vào [Google Cloud Console](https://console.cloud.google.com)
2. Tạo Project mới hoặc chọn project có sẵn
3. **APIs & Services → Credentials → Create Credentials → OAuth 2.0 Client ID**
4. Application type: **Web application**
5. Authorized redirect URIs: `http://localhost:8081/login/oauth2/code/google`
6. Copy **Client ID** và **Client Secret**
7. Set environment variables:
   ```
   GOOGLE_CLIENT_ID=your-client-id
   GOOGLE_CLIENT_SECRET=your-client-secret
   ```

### 13.7 Setup GitHub OAuth2 Credentials

1. Vào [GitHub Developer Settings](https://github.com/settings/developers)
2. **OAuth Apps → New OAuth App**
3. Homepage URL: `http://localhost:8081`
4. Authorization callback URL: `http://localhost:8081/login/oauth2/code/github`
5. Copy **Client ID** và **Client Secret**
6. Set environment variables:
   ```
   GITHUB_CLIENT_ID=your-client-id
   GITHUB_CLIENT_SECRET=your-client-secret
   ```

### 13.8 Frontend Handling (React Example)

```jsx
// OAuthRedirectPage.jsx
function OAuthRedirectPage() {
    const params = new URLSearchParams(window.location.search);
    const token = params.get('token');
    const refreshToken = params.get('refresh_token');
    const error = params.get('error');

    useEffect(() => {
        if (token) {
            localStorage.setItem('accessToken', token);
            localStorage.setItem('refreshToken', refreshToken);
            window.location.href = '/';  // Redirect to home
        } else if (error) {
            alert('Login failed: ' + error);
            window.location.href = '/login';
        }
    }, []);

    return <div>Processing login...</div>;
}

// LoginPage.jsx
function LoginPage() {
    return (
        <div>
            <form>{/* Email/password form */}</form>

            <a href="http://localhost:8081/oauth2/authorize/google">
                Login with Google
            </a>
            <a href="http://localhost:8081/oauth2/authorize/github">
                Login with GitHub
            </a>
        </div>
    );
}
```

---

## 14. Testing

### 14.1 Unit Test Pattern
```java
class AuthControllerTest {
    private AuthService authService;
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        authService = mock(AuthService.class);
        AuthController controller = new AuthController(authService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();
    }

    @Test
    void register_returns201() throws Exception {
        when(authService.register(any())).thenReturn(buildAuthResponse());

        mockMvc.perform(post("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"email\":\"test@test.com\",\"password\":\"Password1!\",\"firstName\":\"John\",\"lastName\":\"Doe\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.success").value(true))
            .andExpect(jsonPath("$.data.accessToken").exists());
    }
}
```

### 14.2 Test với H2 (application-test.yml)
```yaml
spring:
  datasource:
    url: jdbc:h2:mem:test;MODE=PostgreSQL
    driver-class-name: org.h2.Driver
  jpa:
    hibernate:
      ddl-auto: create-drop
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: test-id
            client-secret: test-secret
          github:
            client-id: test-id
            client-secret: test-secret
```

### 14.3 Mockito cho Redis
```java
// Trong test khi cần mock Redis:
RedisTemplate<String, Object> redisTemplate = mock(RedisTemplate.class);
ValueOperations<String, Object> valueOps = mock(ValueOperations.class);
when(redisTemplate.opsForValue()).thenReturn(valueOps);
```

---

## 15. Design Patterns Được Sử Dụng

| Pattern | Nơi Sử Dụng | Mục Đích |
|---------|-------------|----------|
| **Strategy** | `OAuth2UserInfo` + `GoogleOAuth2UserInfo` + `GitHubOAuth2UserInfo` | Mỗi provider extract info khác nhau |
| **Factory** | `OAuth2UserInfoFactory` | Tạo strategy đúng loại theo provider |
| **Adapter** | `UserPrincipal` implements `UserDetails` | Convert User entity → Spring Security interface |
| **Chain of Responsibility** | `SecurityFilterChain` + `JwtAuthenticationFilter` | Request đi qua chuỗi filters |
| **Interceptor** | `RateLimitInterceptor` | Chặn request trước controller |
| **Template Method** | `DefaultOAuth2UserService.loadUser()` | Override để customize OAuth2 flow |
| **Service Layer** | `AuthService`, `TokenBlacklistService` | Tách business logic |
| **Repository** | `UserRepository`, `RefreshTokenRepository` | Data access abstraction |
| **Builder** | `User.builder()`, `AuthResponse.builder()` | Tạo object phức tạp |
| **DTO** | Request/Response objects | Transfer data between layers |

---

## 16. Checklist Bảo Mật

### ✅ Đã Implement
- [x] BCrypt-12 password hashing (chống brute force)
- [x] JWT stateless authentication (access token 15 phút)
- [x] Refresh token rotation (7 ngày, revocable)
- [x] Token blacklist trên Redis (logout thực sự vô hiệu hóa token)
- [x] Rate limiting (10 requests/60 giây trên auth endpoints)
- [x] Account lockout (5 failed attempts → lock 30 phút, auto-unlock)
- [x] Email verification (24h TTL)
- [x] Password reset (60 phút TTL, force re-login sau reset)
- [x] Password complexity (8+ ký tự, uppercase, lowercase, digit, special)
- [x] Security headers (X-Content-Type-Options, X-Frame-Options: DENY, HSTS)
- [x] CORS configuration (chỉ cho phép frontend origins)
- [x] CSRF disabled (stateless API — an toàn vì dùng Bearer token)
- [x] OAuth2 social login (Google, GitHub) — email verified tự động
- [x] Account linking (local → OAuth2)
- [x] Stateless OAuth2 state management (cookie-based)
- [x] Anti email enumeration (forgot-password luôn trả success)
- [x] IP tracking cho login

### 🔲 Có Thể Thêm (Advanced)
- [ ] Two-factor authentication (TOTP)
- [ ] Device fingerprinting
- [ ] Suspicious login detection
- [ ] Password breach check (HaveIBeenPwned API)
- [ ] Audit logging

---

## 17. Cách Setup & Chạy

### Prerequisites
1. **Java 21** — [Download](https://jdk.java.net/21/)
2. **PostgreSQL** — `CREATE DATABASE ecommerce;`
3. **Redis** — [Download](https://redis.io/download/) hoặc Docker: `docker run -p 6379:6379 redis`

### Environment Variables
```bash
# Bắt buộc
export JWT_SECRET=myVeryLongSecretKeyForJWTTokenGeneration256BitsLong2024

# OAuth2 (tùy chọn — nếu không set, social login sẽ disable)
export GOOGLE_CLIENT_ID=xxx
export GOOGLE_CLIENT_SECRET=xxx
export GITHUB_CLIENT_ID=xxx
export GITHUB_CLIENT_SECRET=xxx

# Email (tùy chọn — nếu không set, email sẽ log ra console)
export MAIL_USERNAME=your-gmail@gmail.com
export MAIL_PASSWORD=your-app-password
```

### Chạy
```bash
cd backend
mvn clean compile
mvn spring-boot:run
```

### Test APIs
```bash
# Register
curl -X POST http://localhost:8081/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"Password1!","firstName":"John","lastName":"Doe"}'

# Login
curl -X POST http://localhost:8081/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"Password1!"}'

# OAuth2 (mở trong browser)
# Google: http://localhost:8081/oauth2/authorize/google
# GitHub: http://localhost:8081/oauth2/authorize/github

# Protected endpoint (dùng access token)
curl http://localhost:8081/api/v1/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

### Run Tests
```bash
mvn test  # 51 tests — all should pass
```

---

## Thứ Tự Implement (Step-by-Step)

Nếu bạn muốn code lại từ đầu, hãy implement theo thứ tự này:

1. **Base setup** — Spring Initializr, dependencies, application.yml
2. **Entity layer** — BaseEntity → User, RefreshToken, enums
3. **Repository layer** — UserRepository, RefreshTokenRepository
4. **Security core** — JwtTokenProvider, UserPrincipal, CustomUserDetailsService
5. **JWT Filter** — JwtAuthenticationFilter, JwtAuthenticationEntryPoint
6. **SecurityConfig** — basic config (chưa có OAuth2)
7. **DTOs** — Request/Response classes
8. **AuthService** — register + login
9. **AuthController** — register + login endpoints
10. **Test** — Chạy thử register/login
11. **Refresh token** — RefreshTokenService, refresh endpoint
12. **Logout** — TokenBlacklistService, logout endpoints
13. **Email verification** — Redis token + EmailService
14. **Password reset** — Forgot/reset password flow
15. **Rate limiting** — RateLimitInterceptor + WebMvcConfig
16. **Account lockout** — Failed attempts tracking + auto-unlock
17. **Security headers** — Update SecurityConfig
18. **OAuth2 setup** — OAuth2UserInfo (Strategy) + Factory
19. **OAuth2 service** — CustomOAuth2UserService
20. **OAuth2 handlers** — Success/Failure handlers + Cookie repo
21. **Update SecurityConfig** — Add oauth2Login()
22. **OAuth2 Controller** — Providers endpoint
23. **Tests** — Unit tests cho tất cả
24. **Postman** — Import collection, test manually

> **Tip**: Mỗi bước xong, commit code. Nếu sai, dễ rollback!

---

*Tài liệu được tạo tự động — phản ánh đúng codebase hiện tại của project.*
