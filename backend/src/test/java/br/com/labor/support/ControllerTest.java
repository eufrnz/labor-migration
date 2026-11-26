package br.com.labor.support;

import br.com.labor.config.CorsProperties;
import br.com.labor.config.JwtConfig;
import br.com.labor.config.JwtProperties;
import br.com.labor.config.OpenApiConfig;
import br.com.labor.config.SecurityConfig;
import br.com.labor.config.StorageProperties;
import br.com.labor.security.ProblemDetailSecurityHandlers;
import br.com.labor.service.JwtTokenService;
import br.com.labor.validator.EmailDomainChecker;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.time.Clock;
import org.springdoc.core.configuration.SpringDocConfiguration;
import org.springdoc.core.properties.SpringDocConfigProperties;
import org.springdoc.core.properties.SwaggerUiConfigProperties;
import org.springdoc.webmvc.core.configuration.SpringDocWebMvcConfiguration;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;

/**
 * MVC slice with the real security configuration (JWT decoding, 401/403 handlers, method security),
 * the global exception handler and springdoc. Services are mocked by each test.
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@WebMvcTest
@ActiveProfiles("test")
@Import({SecurityConfig.class, JwtConfig.class, ProblemDetailSecurityHandlers.class, JwtTokenService.class,
        OpenApiConfig.class, EmailDomainChecker.class, ControllerTest.TestBeans.class})
@ImportAutoConfiguration({SpringDocConfiguration.class, SpringDocWebMvcConfiguration.class})
@EnableConfigurationProperties({JwtProperties.class, CorsProperties.class, StorageProperties.class,
        SpringDocConfigProperties.class, SwaggerUiConfigProperties.class})
public @interface ControllerTest {

    class TestBeans {
        @Bean
        Clock clock() {
            return Clock.systemUTC();
        }

        @Bean
        TestTokens testTokens(JwtTokenService jwtTokenService) {
            return new TestTokens(jwtTokenService);
        }
    }
}
