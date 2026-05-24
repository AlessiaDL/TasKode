package it.alessiadl.taskode.support.authentication;


import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;


public class SecurityUtils {

    private static Jwt getJwtToken(){
        JwtAuthenticationToken authenticationToken = (JwtAuthenticationToken) SecurityContextHolder.getContext().getAuthentication();
        return (Jwt) authenticationToken.getCredentials();
    }

    public static String getEmail() {
        Jwt jwt=getJwtToken();
        String email = (String) jwt.getClaims().get("email");
        return email;
    }

    public static String getUsername(){
        Jwt jwt=getJwtToken();
        return jwt.getClaim("preferred_username");
    }

    public static Integer getUserId() {
        Jwt jwt = getJwtToken();
        Object userId = jwt.getClaims().get("userId");
        if (userId instanceof Long) {
            return ((Long) userId).intValue();
        }
        return (Integer) userId;
    }

    public static String getKeycloakId() {
        return getJwtToken().getSubject();
    }



}