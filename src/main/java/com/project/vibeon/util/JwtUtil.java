package com.project.vibeon.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Component
public class JwtUtil {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.access.token.expiration}")
    private Long accessTokenExpirationTime;
    @Value("${jwt.refresh.token.expiration}")
    private Long refreshTokenExpiration;
    private SecretKey getSigninKey(){
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }
    public String generateAccessToken(Long id,String name,String email,String role){
        Map<String,Object>claims=new HashMap<>();
        claims.put("id",id);
        claims.put("name",name);
        claims.put("email",email);
        claims.put("role",role);
        claims.put("type","ACCESS");
        return createToken(claims,email,accessTokenExpirationTime);
    }
    public String generateRefreshToken(Long id,String email){
     Map<String,Object>claims=new HashMap<>();
     claims.put("id",id);
     claims.put("email",email);
     claims.put("type","REFRESH");
     return createToken(claims,email,refreshTokenExpiration);
    }
    private String  createToken(Map<String,Object>claims,String email,Long accessTokenExpirationTime){
        Date now=new Date();
        Date expiryDate=new Date(now.getTime()+accessTokenExpirationTime);
        return Jwts.builder().setClaims(claims).setSubject(email).setIssuedAt(now).setExpiration(expiryDate).signWith(getSigninKey()).compact();
    }
    public Long extractId(String token){
        return extractClaim(token,claims->claims.get("id",Long.class));
    }
    public String extractName(String  token){
        return extractClaim(token,claims -> claims.get("name",String.class));
    }
    public String extractEmail(String token){
        return extractClaim(token,claims -> claims.get("email",String.class));
    }
    public String extractRole(String token){
        return extractClaim(token,claims -> claims.get("role",String.class));
    }
    public String extractTypeOfToken(String token){
        return extractClaim(token,claims -> claims.get("type",String.class));
    }
    public Date expirationOfToken(String token){
        return extractClaim(token,Claims::getExpiration );
    }
    public Boolean isTokenExpired(String token){
        return expirationOfToken(token).before(new Date());
    }
   public Boolean validateToken(String token,String email){
        final String extractEmail=extractEmail(token);
        return (extractEmail.equals(email) && !isTokenExpired(token));
   }
   public Boolean isAccessToken(String token){
        return "ACCESS".equals(extractTypeOfToken(token));
   }
   public Boolean isRefreshToken(String token){
        return "REFRESH".equals(extractTypeOfToken(token));
   }

    private <T> T extractClaim(String token, Function<Claims,T> claimResolver) {
         final Claims claims=extractAllClaims(token);
         return claimResolver.apply(claims);
    }


    private Claims extractAllClaims(String token) {
return Jwts.parserBuilder().setSigningKey(getSigninKey()).setAllowedClockSkewSeconds(60).build().parseClaimsJws(token).getBody();
    }
}
