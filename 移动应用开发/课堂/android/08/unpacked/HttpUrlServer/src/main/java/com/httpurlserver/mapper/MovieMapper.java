package com.httpurlserver.mapper;

import com.httpurlserver.entity.Movie;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * MyBatis Mapper：SQL 写在 resources/mapper/MovieMapper.xml 里。
 */
@Mapper
public interface MovieMapper {

    List<Movie> selectAllMovies();

    /** 按主键整行更新，返回受影响行数（0 = id 不存在） */
    int updateMovie(Movie movie);
}
