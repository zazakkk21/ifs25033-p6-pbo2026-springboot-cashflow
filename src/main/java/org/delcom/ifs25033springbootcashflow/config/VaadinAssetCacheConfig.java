package org.delcom.ifs25033springbootcashflow.config;

import jakarta.servlet.Filter;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class VaadinAssetCacheConfig {

    private static final String CACHE_CONTROL = "Cache-Control";
    private static final String IMMUTABLE_CACHE_POLICY = "public, max-age=31536000, immutable";

    @Bean
    public FilterRegistrationBean<Filter> vaadinBuildAssetCacheFilter() {
        FilterRegistrationBean<Filter> registration = new FilterRegistrationBean<>();
        registration.setFilter((request, response, chain) -> {
            HttpServletResponse cacheableResponse = new HttpServletResponseWrapper(
                    (HttpServletResponse) response) {
                @Override
                public void setHeader(String name, String value) {
                    if (CACHE_CONTROL.equalsIgnoreCase(name)) {
                        super.setHeader(name, IMMUTABLE_CACHE_POLICY);
                    } else {
                        super.setHeader(name, value);
                    }
                }

                @Override
                public void addHeader(String name, String value) {
                    if (CACHE_CONTROL.equalsIgnoreCase(name)) {
                        super.setHeader(name, IMMUTABLE_CACHE_POLICY);
                    } else {
                        super.addHeader(name, value);
                    }
                }
            };
            cacheableResponse.setHeader(CACHE_CONTROL, IMMUTABLE_CACHE_POLICY);
            chain.doFilter(request, cacheableResponse);
        });
        registration.addUrlPatterns("/VAADIN/build/*");
        registration.setName("vaadinBuildAssetCache");
        return registration;
    }
}
