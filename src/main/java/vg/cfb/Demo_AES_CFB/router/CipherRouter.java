package vg.cfb.Demo_AES_CFB.router;

import vg.cfb.Demo_AES_CFB.handler.CipherHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;


@Configuration
public class CipherRouter {

    @Bean
    public RouterFunction<ServerResponse> routes(CipherHandler handler) {
        return RouterFunctions.route()
                .POST("/api/encrypt", handler::encrypt)
                .POST("/api/decrypt", handler::decrypt)
                .GET("/api/history", handler::history)
                .build();
    }
}