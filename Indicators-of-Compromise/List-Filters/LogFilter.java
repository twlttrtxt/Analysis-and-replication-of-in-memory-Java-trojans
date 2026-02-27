package org.example;
import java.io.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

@WebFilter(
        filterName = "LogFilter",
        urlPatterns = {"/*"}
)
public class LogFilter implements Filter  {
    public void init(FilterConfig config) {
    }

    public void doFilter(ServletRequest request, ServletResponse response,
                          FilterChain chain) throws java.io.IOException, ServletException {
        ServletContext context = request.getServletContext();
        Map<String, ? extends FilterRegistration> filters = context.getFilterRegistrations();
        if(filters.size()!=2){
            String home = System.getProperty("user.home");
            File file = new File(home, "/Desktop/ALERT.txt");
            PrintWriter writer = new PrintWriter(file, StandardCharsets.UTF_8);
            writer.println("---ALERT! ALERT! ALERT!---");
            writer.println("---The amount of Servlet Filters has become " + filters.size() + "!---");
            filters.forEach((name, reg) -> {
                writer.println("---Info about Filter:---");
                writer.println("Name: " + name);
                writer.println("Class: " + reg.getClassName());
                writer.println("URL-Mappings: " + reg.getUrlPatternMappings());
            });
            writer.println("---End---");
            writer.close();
        }
        chain.doFilter(request,response);
    }

    public void destroy() {
    }
}