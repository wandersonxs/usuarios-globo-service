package br.com.globo.sa.usuarios.configs;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Usuários API")
                        .description("""
                                API responsável pelo gerenciamento de usuários do sistema.
                                
                                Esta API expõe operações para criação, consulta, atualização e remoção de usuários,
                                seguindo os princípios REST e documentação OpenAPI 3.1.
                                """)
                        .version("v1")
                        .contact(new Contact()
                                .name("Equipe Globo SA")
                                .email("contato@globo.com.br")
                                .url("https://www.globo.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html"))
                );
    }
}