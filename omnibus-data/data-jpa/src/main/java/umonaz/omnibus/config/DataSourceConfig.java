package umonaz.omnibus.config;

import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Map;
import javax.sql.DataSource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;

@EnableJpaRepositories(
        basePackages = "umonaz.omnibus",
        excludeFilters = @Filter(type = FilterType.REGEX, pattern = "umonaz\\.omnibus\\.data\\..*"),
        entityManagerFactoryRef = "localEntityManagerFactoryBean",
        transactionManagerRef = "localTransactionManagerBean")
@Configuration
@Slf4j
public class DataSourceConfig {

    @Bean
    @ConditionalOnMissingBean(DataSource.class)
    @ConfigurationProperties("omnibus-rdb-local")
    DataSource localDataSourceBean() {
        return DataSourceBuilder.create().build();
    }

    @Bean
    @ConditionalOnMissingBean(LocalContainerEntityManagerFactoryBean.class)
    LocalContainerEntityManagerFactoryBean localEntityManagerFactoryBean() {
        DataSource localDataSource = localDataSourceBean();

        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(localDataSource);
        em.setBeanName("omnibus-api-local-EntityMangerFactory");
        em.setPackagesToScan("umonaz.omnibus");
        em.setJpaVendorAdapter(new HibernateJpaVendorAdapter());

        em.setJpaPropertyMap(Map.of(
                "hibernate.hbm2ddl.auto", "update",
                "hibernate.show_sql", "true",
                "hibernate.format_sql", "true"));

        if (log.isInfoEnabled()) {
            log.info("[DB 연결 설정이 되어있지 않습니다. 로컬로 진행합니다]");

            if (localDataSource instanceof HikariDataSource localHikariDataSource) {
                log.info(
                        "[DB 정보] username: {}, url: {}",
                        localHikariDataSource.getUsername(),
                        localHikariDataSource.getJdbcUrl());
            } else {
                try (Connection connection = localDataSource.getConnection(); ) {
                    DatabaseMetaData databaseMetaData = connection.getMetaData();

                    log.info(
                            "[DB 정보] username: {}, url: {}",
                            databaseMetaData.getUserName(),
                            databaseMetaData.getURL().toString());
                } catch (SQLException sqlException) {
                    log.error("[오류 발생]: {}", sqlException.getMessage());
                }
            }
        }
        return em;
    }

    @Bean
    @ConditionalOnMissingBean(PlatformTransactionManager.class)
    PlatformTransactionManager localTransactionManagerBean() {
        JpaTransactionManager jpaTransactionManager = new JpaTransactionManager();
        jpaTransactionManager.setEntityManagerFactory(
                localEntityManagerFactoryBean().getObject());
        return jpaTransactionManager;
    }
}
