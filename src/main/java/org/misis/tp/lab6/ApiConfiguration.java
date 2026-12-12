package org.misis.tp.lab6;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.misis.tp.lab3.game.GameFacade;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.List;

@Configuration
public class ApiConfiguration {

    @Bean
    public GameFacade gameFacade(@Value("${game.save-file}") String saveFile) {
        return new GameFacade(Path.of(saveFile));
    }

    @Bean
    public OpenAPI gameOpenApi() {
        return new OpenAPI()
                .info(new Info().title("API нашей замечательной игры").version("1.0.0"))
                .servers(List.of(new Server().url("/")));
    }

}
