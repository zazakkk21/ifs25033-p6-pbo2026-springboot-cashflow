package org.delcom.ifs25033springbootcashflow.config;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;

class VaadinAssetCacheConfigTests {

    @Test
    void keepsVaadinBuildAssetsImmutableWhenServletSetsItsDefaultCachePolicy() throws Exception {
        var filter = new VaadinAssetCacheConfig().vaadinBuildAssetCacheFilter().getFilter();
        var request = new MockHttpServletRequest("GET", "/VAADIN/build/app-hash.js");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                ((HttpServletResponse) servletResponse).setHeader("Cache-Control", "max-age=3600"));

        assertEquals("public, max-age=31536000, immutable", response.getHeader("Cache-Control"));
    }

    @Test
    void preservesOtherHeadersSetByTheServlet() throws Exception {
        var filter = new VaadinAssetCacheConfig().vaadinBuildAssetCacheFilter().getFilter();
        var request = new MockHttpServletRequest("GET", "/VAADIN/build/app-hash.js");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                ((HttpServletResponse) servletResponse).setHeader("Content-Type", "text/javascript"));

        assertEquals("text/javascript", response.getHeader("Content-Type"));
    }

    @Test
    void keepsCacheControlImmutableWhenServletAddsItWithDifferentCase() throws Exception {
        var filter = new VaadinAssetCacheConfig().vaadinBuildAssetCacheFilter().getFilter();
        var request = new MockHttpServletRequest("GET", "/VAADIN/build/app-hash.js");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                ((HttpServletResponse) servletResponse).addHeader("cache-control", "no-store"));

        assertEquals("public, max-age=31536000, immutable", response.getHeader("cache-control"));
    }

    @Test
    void preservesOtherHeadersAddedByTheServlet() throws Exception {
        var filter = new VaadinAssetCacheConfig().vaadinBuildAssetCacheFilter().getFilter();
        var request = new MockHttpServletRequest("GET", "/VAADIN/build/app-hash.js");
        var response = new MockHttpServletResponse();

        filter.doFilter(request, response, (servletRequest, servletResponse) ->
                ((HttpServletResponse) servletResponse).addHeader("X-Custom-Header", "custom-value"));

        assertEquals("custom-value", response.getHeader("X-Custom-Header"));
    }
}
