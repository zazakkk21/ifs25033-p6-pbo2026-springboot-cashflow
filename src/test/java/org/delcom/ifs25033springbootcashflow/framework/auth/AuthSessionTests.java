package org.delcom.ifs25033springbootcashflow.framework.auth;

import com.vaadin.flow.internal.CurrentInstance;
import com.vaadin.flow.server.VaadinRequest;
import com.vaadin.flow.server.VaadinResponse;
import com.vaadin.flow.server.VaadinService;
import com.vaadin.flow.server.VaadinSession;
import jakarta.servlet.http.Cookie;
import org.delcom.ifs25033springbootcashflow.domain.entity.Role;
import org.delcom.ifs25033springbootcashflow.domain.entity.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthSessionTests {

    @AfterEach
    void clearVaadinCurrentInstances() {
        CurrentInstance.clearAll();
    }

    @Test
    void writesSecureCookieForHttpsRequest() {
        VaadinRequest request = mock(VaadinRequest.class);
        when(request.isSecure()).thenReturn(true);
        VaadinResponse response = mock(VaadinResponse.class);
        setCurrentRequestAndResponse(request, response);
        VaadinSession.setCurrent(mock(VaadinSession.class));

        AuthSession.login(new User(42, "user", "hash", "Test User", Role.USER, null));

        Cookie cookie = captureCookie(response);
        assertTrue(cookie.getSecure());
        assertEquals("42", cookie.getValue());
    }

    @Test
    void writesSecureCookieForHttpRequest() {
        VaadinRequest request = mock(VaadinRequest.class);
        when(request.isSecure()).thenReturn(false);
        VaadinResponse response = mock(VaadinResponse.class);
        setCurrentRequestAndResponse(request, response);
        VaadinSession.setCurrent(mock(VaadinSession.class));

        AuthSession.login(new User(42, "user", "hash", "Test User", Role.USER, null));

        assertTrue(captureCookie(response).getSecure());
    }

    @Test
    void clearsCookieWithSecureFlagForHttpsRequest() {
        VaadinRequest request = mock(VaadinRequest.class);
        when(request.isSecure()).thenReturn(true);
        VaadinResponse response = mock(VaadinResponse.class);
        setCurrentRequestAndResponse(request, response);

        AuthSession.logout();

        Cookie cookie = captureCookie(response);
        assertTrue(cookie.getSecure());
        assertEquals(0, cookie.getMaxAge());
    }

    @Test
    void defaultsToSecureCookieWhenRequestIsNull() {
        VaadinResponse response = mock(VaadinResponse.class);
        setCurrentRequestAndResponse(null, response);

        AuthSession.logout();

        assertTrue(captureCookie(response).getSecure());
    }

    private static void setCurrentRequestAndResponse(VaadinRequest request, VaadinResponse response) {
        VaadinService service = mock(VaadinService.class, CALLS_REAL_METHODS);
        service.setCurrentInstances(request, response);
    }

    private static Cookie captureCookie(VaadinResponse response) {
        ArgumentCaptor<Cookie> cookieCaptor = ArgumentCaptor.forClass(Cookie.class);
        verify(response).addCookie(cookieCaptor.capture());
        return cookieCaptor.getValue();
    }
}
