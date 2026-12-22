package com.httpurlserver.controller;

import com.httpurlserver.entity.Movie;
import com.httpurlserver.mapper.MovieMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 电影列表接口：数据来自 MyBatis（H2 文件库），直接返回 JSON。
 */
@RestController
public class MovieController {

    @Autowired
    private MovieMapper movieMapper;

    /** GET /list-servlet */
    @GetMapping("/list-servlet")
    public Map<String, Object> list() {
        List<Movie> movies = movieMapper.selectAllMovies();
        System.out.println("========== 收到 /list-servlet 请求 ==========");
        System.out.println("返回电影数量: " + movies.size());
        System.out.println("=============================================");

        List<Map<String, Object>> data = new ArrayList<>();
        for (Movie movie : movies) {
            data.add(toRow(movie));
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }

    /**
     * POST /update-movie
     * body: {"id":1,"title":"肖申克的救赎","year":"1994","rating":"9.7","genre":"剧情/犯罪"}
     * 客户端在表格里改完一行（回车 / 点到别处）就会把整行发过来，MyBatis 回写数据库。
     */
    @PostMapping("/update-movie")
    public Map<String, Object> update(@RequestBody(required = false) Map<String, Object> body) {
        Map<String, Object> result = new LinkedHashMap<>();
        if (body == null || body.get("id") == null) {
            result.put("code", 400);
            result.put("message", "缺少 id，无法定位要更新哪一行");
            result.put("data", new ArrayList<>());
            return result;
        }

        Movie movie = new Movie();
        try {
            movie.setId(Integer.valueOf(String.valueOf(body.get("id")).trim()));
        } catch (NumberFormatException e) {
            result.put("code", 400);
            result.put("message", "id 必须是整数");
            result.put("data", new ArrayList<>());
            return result;
        }
        movie.setTitle(trimToEmpty(body.get("title")));
        movie.setYear(trimToEmpty(body.get("year")));
        movie.setRating(trimToEmpty(body.get("rating")));
        movie.setGenre(trimToEmpty(body.get("genre")));

        System.out.println("========== 收到 /update-movie 请求 ==========");
        System.out.println("id=" + movie.getId() + " title=" + movie.getTitle()
                + " year=" + movie.getYear() + " rating=" + movie.getRating() + " genre=" + movie.getGenre());

        int rows = movieMapper.updateMovie(movie);
        System.out.println("受影响行数: " + rows);
        System.out.println("============================================");

        List<Map<String, Object>> data = new ArrayList<>();
        if (rows == 0) {
            result.put("code", 404);
            result.put("message", "id=" + movie.getId() + " 不存在");
            result.put("data", data);
            return result;
        }
        data.add(toRow(movie));
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }

    private Map<String, Object> toRow(Movie movie) {
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("id", movie.getId());
        row.put("title", movie.getTitle());
        row.put("year", movie.getYear());
        row.put("rating", movie.getRating());
        row.put("genre", movie.getGenre());
        return row;
    }

    private String trimToEmpty(Object value) {
        return value == null ? "" : String.valueOf(value).trim();
    }
}
