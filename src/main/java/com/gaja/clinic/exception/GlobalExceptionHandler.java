package com.gaja.clinic.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.view.RedirectView;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handleNotFound(ResourceNotFoundException ex) {
        return "error/not-found";
    }

    /**
     * Browser form re-submit often POSTs again to /account/login (page URL),
     * which produced Whitelabel 405. Always recover with a clean GET.
     */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public RedirectView handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex,
                                               HttpServletRequest request) {
        RedirectView redirect = new RedirectView("/account/login");
        redirect.setStatusCode(HttpStatus.SEE_OTHER);
        redirect.setHttp10Compatible(false);
        return redirect;
    }
}
