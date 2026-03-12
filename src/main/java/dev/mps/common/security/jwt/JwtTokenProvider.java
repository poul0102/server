package dev.mps.common.security.jwt;

import dev.mps.common.exception.CustomException;
import dev.mps.common.exception.ErrorCode;
import dev.mps.common.security.CustomUserDetails;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.security.Key;
import java.time.Instant;
import java.util.Date;

@Component
@RequiredArgsConstructor
public class JwtTokenProvider {

    @Value("${jwt.secret}")
    private String secretKey;

    @Value("${jwt.access-expiration}")
    private long accessTokenExpiration;

    @Value("${jwt.refresh-expiration}")
    private long refreshTokenExpiration;

    private Key key;
    private JwtParser jwtParser;

    @PostConstruct
    public void init() {
        this.key = Keys.hmacShaKeyFor(secretKey.getBytes(java.nio.charset.StandardCharsets.UTF_8));

        this.jwtParser = Jwts.parserBuilder().setSigningKey(key).build();
    }

    public String createAccessToken(Long id, String username, String role) {
        Claims claims = Jwts.claims();
        claims.put("role", role);
        claims.put("userId", id);
        claims.put("type", "ACCESS");

        return createToken(username, accessTokenExpiration, claims);
    }

    public String createRefreshToken(Long userId) {
        Claims claims = Jwts.claims();
        claims.put("type", "REFRESH");

        return createToken(String.valueOf(userId), refreshTokenExpiration, claims);
    }

    public long getRefreshTokenExpiration() {
        return refreshTokenExpiration;
    }

    public Instant getRefreshTokenExpiredAt() {
        return Instant.now().plusMillis(refreshTokenExpiration);
    }

    public void validateToken(String token) {
        try {
            jwtParser.parseClaimsJws(token);
        } catch (JwtException | IllegalArgumentException e) {
            throw new CustomException(ErrorCode.INVALID_TOKEN);
        }
    }

    public Authentication getAuthentication(String token) {
        Claims claims = parseClaims(token);

        if (!"ACCESS".equals(claims.get("type"))) {
            throw new CustomException(ErrorCode.INVALID_TOKEN);
        }

        Long id = claims.get("userId", Long.class);
        String username = claims.getSubject();
        String role = claims.get("role", String.class);

        if (id == null || !StringUtils.hasText(username) || !StringUtils.hasText(role)) {
            throw new CustomException(ErrorCode.INVALID_TOKEN);
        }

        CustomUserDetails userDetails = CustomUserDetails.of(id, username, "", role);

        return new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
    }

    private String createToken(String subject, long expiration, Claims claims) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .setSubject(subject)
                .addClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(key)
                .compact();
    }

    private Claims parseClaims(String token) {
        return jwtParser.parseClaimsJws(token).getBody();
    }
}
