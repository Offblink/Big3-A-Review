package com.httpurlserver.entity;

/**
 * 电影实体：与 H2 里的 movie 表一一对应。
 * release_year 用 SQL 别名映射成 JSON 里的 year（year 在 H2 里是保留字，不能直接当列名）。
 */
public class Movie {
    private Integer id;
    private String title;
    private String year;
    private String rating;
    private String genre;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getYear() { return year; }
    public void setYear(String year) { this.year = year; }

    public String getRating() { return rating; }
    public void setRating(String rating) { this.rating = rating; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }
}
