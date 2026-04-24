package com.ntq.mailserver.filters;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingRequestWrapper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

@Component
public class RequestLoggingFilter implements jakarta.servlet.Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        // Wrap request để lưu trữ nội dung
        ContentCachingRequestWrapper wrappedRequest = new ContentCachingRequestWrapper((HttpServletRequest) request);

        // Log thông tin request
        System.out.println("Incoming request: " + wrappedRequest.getMethod() + " " + wrappedRequest.getRequestURI());
        System.out.println("Content-Type: " + wrappedRequest.getContentType());
        System.out.println("Headers: " + Collections.list(wrappedRequest.getHeaderNames()));

        // Tiếp tục chuỗi filter với wrapped request
        chain.doFilter(wrappedRequest, response);

        // Sau khi request được xử lý, đọc nội dung đã cache để log
        String rawPayload = new String(wrappedRequest.getContentAsByteArray(), StandardCharsets.UTF_8);
        System.out.println("Raw payload: " + rawPayload);
    }
}