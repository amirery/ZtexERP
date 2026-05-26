package com.example.app.common.security;

import com.example.app.common.web.BusinessException;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Service
public class RequestHeaderCurrentUserService implements CurrentUserService {

    public static final String HEADER_LOGIN_USER_NAME = "X-Login-User-Name";
    public static final String HEADER_AUTHORIZATION = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String MOCK_USER_TOKEN_PREFIX = "mock-user:";

    @Override
    public String getCurrentUserName() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new BusinessException(HttpStatus.UNAUTHORIZED, "Missing current user request context");
        }

        HttpServletRequest request = attributes.getRequest();
        String currentUserName = request.getHeader(HEADER_LOGIN_USER_NAME);
        if (StringUtils.hasText(currentUserName)) {
            return currentUserName.trim();
        }

        String currentUserFromToken = extractUserNameFromAuthorization(request.getHeader(HEADER_AUTHORIZATION));
        if (StringUtils.hasText(currentUserFromToken)) {
            return currentUserFromToken;
        }

        throw new BusinessException(
                HttpStatus.UNAUTHORIZED,
                "Missing request header: " + HEADER_LOGIN_USER_NAME + " or Authorization");
    }

    private String extractUserNameFromAuthorization(String authorization) {
        if (!StringUtils.hasText(authorization) || !authorization.startsWith(TOKEN_PREFIX)) {
            return null;
        }

        String token = authorization.substring(TOKEN_PREFIX.length()).trim();
        if (!token.startsWith(MOCK_USER_TOKEN_PREFIX)) {
            return null;
        }

        String encodedUserName = token.substring(MOCK_USER_TOKEN_PREFIX.length()).trim();
        if (!StringUtils.hasText(encodedUserName)) {
            return null;
        }
        return decodeBase64UserName(encodedUserName);
    }

    private String decodeBase64UserName(String encodedUserName) {
        try {
            byte[] bytes = Base64.getUrlDecoder().decode(encodedUserName);
            String currentUserName = new String(bytes, StandardCharsets.UTF_8).trim();
            return StringUtils.hasText(currentUserName) ? currentUserName : null;
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }
}
