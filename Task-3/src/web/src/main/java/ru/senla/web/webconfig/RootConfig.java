package ru.senla.web.webconfig;

import config.JpaConfig;
import config.LiquibaseConfig;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@ComponentScan(basePackages = { "features", "dao", "config", "app", "view" })
@Import({ JpaConfig.class, LiquibaseConfig.class })
public class RootConfig {
}