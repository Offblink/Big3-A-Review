package com.httpurlserver.config;

import org.springframework.beans.factory.InitializingBean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

/**
 * 启动时建表 + 首次灌入电影数据（H2 文件库，免安装数据库）。
 * 只负责准备数据，查询/修改仍走 MyBatis Mapper。
 * 注意：不再 DROP 表 —— 数据在 ${catalina.base}/data/httpurl.mv.db 里，重启后要保留。
 */
@Component
public class DatabaseInitializer implements InitializingBean {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseInitializer(DataSource dataSource) {
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void afterPropertiesSet() {
        jdbcTemplate.execute("CREATE TABLE IF NOT EXISTS movie ("
                + "id INT PRIMARY KEY,"
                + "title VARCHAR(100) NOT NULL,"
                + "release_year VARCHAR(4) NOT NULL,"
                + "rating VARCHAR(8) NOT NULL,"
                + "genre VARCHAR(50) NOT NULL)");

        Integer existing = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM movie", Integer.class);
        if (existing != null && existing > 0) {
            return;   // 已有数据（含上次运行时的修改），不覆盖
        }

        String[][] movies = {
                {"肖申克的救赎", "1994", "9.7", "剧情/犯罪"},
                {"霸王别姬", "1993", "9.6", "剧情/爱情"},
                {"阿甘正传", "1994", "9.5", "剧情/爱情"},
                {"泰坦尼克号", "1997", "9.4", "剧情/爱情"},
                {"千与千寻", "2001", "9.4", "动画/奇幻"},
                {"盗梦空间", "2010", "9.3", "科幻/悬疑"},
                {"星际穿越", "2014", "9.4", "科幻/冒险"},
                {"流浪地球", "2019", "7.9", "科幻/冒险"}
        };
        for (int i = 0; i < movies.length; i++) {
            jdbcTemplate.update("INSERT INTO movie (id, title, release_year, rating, genre) VALUES (?,?,?,?,?)",
                    i + 1, movies[i][0], movies[i][1], movies[i][2], movies[i][3]);
        }
    }
}
