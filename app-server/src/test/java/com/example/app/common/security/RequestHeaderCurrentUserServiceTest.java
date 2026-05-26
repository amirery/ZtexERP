package com.example.app.common.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.example.app.common.web.BusinessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

class RequestHeaderCurrentUserServiceTest {

    private final RequestHeaderCurrentUserService currentUserService = new RequestHeaderCurrentUserService();

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void getCurrentUserNameReadsHeaderValue() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(RequestHeaderCurrentUserService.HEADER_LOGIN_USER_NAME, "  \u8521\u6e29\u8339  ");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        String currentUserName = currentUserService.getCurrentUserName();

        assertEquals("\u8521\u6e29\u8339", currentUserName);
    }

    @Test
    void getCurrentUserNameReadsAuthorizationTokenWhenHeaderMissing() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader(
                RequestHeaderCurrentUserService.HEADER_AUTHORIZATION,
                "Bearer mock-user:\u8521\u6e29\u8339:token-123");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        String currentUserName = currentUserService.getCurrentUserName();

        assertEquals("\u8521\u6e29\u8339", currentUserName);
    }

    @Test
    void getCurrentUserNameRejectsMissingHeaderAndAuthorization() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));

        assertThrows(BusinessException.class, currentUserService::getCurrentUserName);
    }
}
