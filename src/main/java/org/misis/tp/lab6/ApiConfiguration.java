package org.misis.tp.lab6;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.misis.tp.lab3.game.GameFacade;
import org.misis.tp.lab3.item.DefaultCatalog;
import org.misis.tp.lab3.item.ItemCatalog;
import org.misis.tp.lab3.storage.CachingHeroRepository;
import org.misis.tp.lab3.storage.FileHeroRepository;
import org.misis.tp.lab3.storage.HeroRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.file.Path;
import java.util.List;

@Configuration
public class ApiConfiguration {

    @Bean
    public ItemCatalog catalog() {
        return DefaultCatalog.create();
    }

    @Bean
    public GameFacade gameFacade(ItemCatalog catalog, HeroRepository repository) {
        return new GameFacade(catalog, repository);
    }

    @Bean
    @ConditionalOnProperty(name = "game.storage", havingValue = "file")
    public HeroRepository fileRepository(ItemCatalog catalog, @Value("${game.save-file}") String saveFile) {
        return new CachingHeroRepository(new FileHeroRepository(Path.of(saveFile), catalog));
    }

    @Bean
    public OpenAPI gameOpenApi() {
        return new OpenAPI()
                .info(new Info().title("API нашей замечательной игры").version("1.0.0")
                        .description("Герои, экспедиции, магазин и экипировка. Журнал хранится до перезапуска сервера."))
                .servers(List.of(new Server().url("/")));
    }

}
