package ro.ucv.inf.ead.spring.config;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;


@Configuration
@ComponentScan(basePackages = "ro.ucv.inf.ead.spring.repository, ro.ucv.inf.ead.spring.service")
public class ApplicationConfig {

}
