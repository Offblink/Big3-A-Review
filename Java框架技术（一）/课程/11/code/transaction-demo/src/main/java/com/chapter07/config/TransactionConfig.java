package com.chapter07.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.springframework.transaction.support.TransactionTemplate;

import javax.sql.DataSource;

/**
 * 事务配置类
 *
 * @EnableTransactionManagement: 启用基于注解的事务管理
 *   - mode: AdviceMode.PROXY（默认）或 AdviceMode.ASPECTJ
 *   - order: 事务切面的优先级（数字越小优先级越高）
 *
 * 事务管理器：
 * - DataSourceTransactionManager: 用于JDBC和MyBatis
 * - JpaTransactionManager: 用于JPA
 * - HibernateTransactionManager: 用于Hibernate
 * - JtaTransactionManager: 用于分布式事务
 */
@Configuration
@EnableTransactionManagement(order = 5) // 事务优先级设置为5，低于AOP切面
@ComponentScan(basePackages = "com.chapter07")
public class TransactionConfig {

    /**
     * 配置数据源事务管理器
     *
     * @param dataSource 数据源（由Spring自动注入）
     * @return 事务管理器
     */
    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        DataSourceTransactionManager transactionManager = new DataSourceTransactionManager();
        transactionManager.setDataSource(dataSource);
        transactionManager.setDefaultTimeout(30); // 默认超时时间30秒
        return transactionManager;
    }

    /**
     * 配置编程式事务模板（可选，用于更细粒度的控制）
     *
     * @param transactionManager 事务管理器
     * @return 事务模板
     */
    @Bean
    public TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setIsolationLevel(TransactionTemplate.ISOLATION_DEFAULT);
        template.setTimeout(30);
        return template;
    }
}
