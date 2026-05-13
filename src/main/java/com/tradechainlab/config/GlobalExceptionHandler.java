package com.tradechainlab.config;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    private boolean isAjax(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        String requested = request.getHeader("X-Requested-With");
        return (accept != null && accept.contains("application/json")) ||
                "XMLHttpRequest".equals(requested);
    }

    @ExceptionHandler(Exception.class)
    public Object handleAll(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception: {}", ex.getMessage(), ex);

        if (isAjax(request)) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "error", "Internal Server Error",
                            "message", ex.getMessage() != null ? ex.getMessage() : "Unknown error",
                            "timestamp", LocalDateTime.now().toString()
                    ));
        }

        ModelAndView mav = new ModelAndView("error-500");
        mav.addObject("message", ex.getMessage());
        mav.setStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        return mav;
    }

    @ExceptionHandler(NoHandlerFoundException.class)
    public Object handle404(NoHandlerFoundException ex, HttpServletRequest request) {
        if (isAjax(request)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "error", "Not Found",
                            "message", "The requested resource was not found",
                            "path", request.getRequestURI(),
                            "timestamp", LocalDateTime.now().toString()
                    ));
        }

        ModelAndView mav = new ModelAndView("error-404");
        mav.addObject("path", request.getRequestURI());
        mav.setStatus(HttpStatus.NOT_FOUND);
        return mav;
    }

    @ExceptionHandler(SecurityException.class)
    public Object handleForbidden(SecurityException ex, HttpServletRequest request) {
        if (isAjax(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "error", "Forbidden",
                            "message", ex.getMessage(),
                            "timestamp", LocalDateTime.now().toString()
                    ));
        }

        ModelAndView mav = new ModelAndView("error-403");
        mav.addObject("message", ex.getMessage());
        mav.setStatus(HttpStatus.FORBIDDEN);
        return mav;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Object handleBadRequest(IllegalArgumentException ex, HttpServletRequest request) {
        if (isAjax(request)) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "error", "Bad Request",
                            "message", ex.getMessage(),
                            "timestamp", LocalDateTime.now().toString()
                    ));
        }

        ModelAndView mav = new ModelAndView("error-500");
        mav.addObject("message", ex.getMessage());
        mav.setStatus(HttpStatus.BAD_REQUEST);
        return mav;
    }
}