package com.ssafy.domain.topic.mapper;

import com.ssafy.domain.topic.model.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CategoryMapper {
    List<Category> getCategories();
    Optional<Category> getCategoryById(Long id);

}