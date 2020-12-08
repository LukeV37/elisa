package atlas.tdaq.elisa.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;

import javax.sql.DataSource;

@Configuration
@Profile({"test","atlr","prod","mysql-local","int8r","pddp","pdsp","epdtdi","mysql-dbod","t2k","epdtdi-gral","epdtdi-piquet","dune-ilaser","oracle"})
public class DBConfig {
    @Bean
    @Primary
    @ConfigurationProperties(prefix = "spring.datasource")
    public DataSource MsgDataSource(){
        return DataSourceBuilder.create().build();
    }

    @Bean
    @ConfigurationProperties(prefix = "spring.configdatasource")
    public DataSource ConfigDataSource(){
        return DataSourceBuilder.create().build();
    }

    @Bean
    public JdbcTemplate jdbcTemplateMsg(@Qualifier("MsgDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplateMsg(@Qualifier("MsgDataSource") DataSource ds) {
        return new NamedParameterJdbcTemplate(ds);
    }

    @Bean
    public JdbcTemplate jdbcTemplateConfig(@Qualifier("ConfigDataSource") DataSource ds) { return new JdbcTemplate(ds); }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplateConfig(@Qualifier("ConfigDataSource") DataSource ds) {
        return new NamedParameterJdbcTemplate(ds);
    }

}
