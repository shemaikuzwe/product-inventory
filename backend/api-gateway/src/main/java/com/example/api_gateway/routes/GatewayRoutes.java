package com.example.api_gateway.routes;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.ServerRequest;
import org.springframework.web.servlet.function.ServerResponse;

import java.time.Instant;

import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.stripPrefix;
import static org.springframework.cloud.gateway.server.mvc.filter.BeforeFilterFunctions.uri;
import static org.springframework.cloud.gateway.server.mvc.filter.BodyFilterFunctions.modifyResponseBody;
import static org.springframework.cloud.gateway.server.mvc.handler.GatewayRouterFunctions.route;
import static org.springframework.cloud.gateway.server.mvc.handler.HandlerFunctions.http;
import static org.springframework.cloud.gateway.server.mvc.predicate.GatewayRequestPredicates.path;

@Configuration
public class GatewayRoutes {


    @Bean
    RouterFunction<ServerResponse> apiRoutes() {
        return route()
                .path("/api/v1", api -> api
                        .add(route("products")
                                .route(path("/products/**"), http())
                                .before(uri("http://localhost:8082"))
                                .before(stripPrefix(1)).after(this::responseInterceptor)
                                .build())
                        .add(route("auth")
                                .route(path("/auth/**"), http())
                                .before(uri("http://localhost:8081"))
                                .after(this::responseInterceptor)
                                .build()))

                .before(stripPrefix(2))
//                .after(this::responseInterceptor)  this one is not working.
                .build();
    }

    private ServerResponse responseInterceptor(ServerRequest request, ServerResponse response) {
        MediaType type = response.headers().getContentType();
       boolean isJson = type != null && (type.isCompatibleWith(MediaType.APPLICATION_JSON)
                || type.isCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
        if (!isJson) return response;

        return modifyResponseBody(Object.class, ApiResponse.class, MediaType.APPLICATION_JSON_VALUE,
                (req, res, body) -> new ApiResponse<>(
                        res.statusCode().is2xxSuccessful() || res.statusCode().is1xxInformational(),
                        Instant.now(),
                        res.statusCode().value(),
                        body,
                        req.servletRequest().getRequestURI() // original /api/v1/... path
                )).apply(request, response);
    }


}

record ApiResponse<T>(boolean success, Instant timestamp, int status, T data, String path) {
}