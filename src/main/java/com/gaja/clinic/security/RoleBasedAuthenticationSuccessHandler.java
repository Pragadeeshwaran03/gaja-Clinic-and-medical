package com.gaja.clinic.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.DefaultRedirectStrategy;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.security.web.savedrequest.HttpSessionRequestCache;
import org.springframework.security.web.savedrequest.RequestCache;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * After login, always send HTTP 303 (See Other) so the browser follows with GET.
 * A plain 302 after POST can be re-POSTed by some browsers, causing
 * "Request method 'POST' is not supported" on role home pages.
 */
@Component
public class RoleBasedAuthenticationSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final RequestCache requestCache = new HttpSessionRequestCache();

    public RoleBasedAuthenticationSuccessHandler() {
        DefaultRedirectStrategy redirectStrategy = new DefaultRedirectStrategy();
        redirectStrategy.setStatusCode(HttpStatus.SEE_OTHER);
        setRedirectStrategy(redirectStrategy);
    }

    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {
        clearAuthenticationAttributes(request);
        requestCache.removeRequest(request, response);

        String returnUrl = request.getParameter("returnUrl");
        if (returnUrl != null && !returnUrl.isBlank() && isLocalUrl(returnUrl)) {
            getRedirectStrategy().sendRedirect(request, response, returnUrl);
            return;
        }

        if (authentication.getPrincipal() instanceof CustomUserDetails userDetails) {
            String redirect = switch (userDetails.getRoleName()) {
                case "MainAdmin" -> "/main-admin/home";
                case "Doctor" -> "/doctor/patient/create";
                case "Pharmacy" -> "/pharmacy/prescription";
                default -> "/";
            };
            getRedirectStrategy().sendRedirect(request, response, redirect);
            return;
        }

        getRedirectStrategy().sendRedirect(request, response, "/");
    }

    private boolean isLocalUrl(String url) {
        return url.startsWith("/") && !url.startsWith("//");
    }
}
