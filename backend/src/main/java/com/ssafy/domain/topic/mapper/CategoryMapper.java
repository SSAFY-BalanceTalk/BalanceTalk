package com.ssafy.domain.topic.mapper;

import com.ssafy.domain.topic.model.Category;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface CategoryMapper {
    List<Category> getCategories();
    Optional<Category> getCategoryById(Long id);
    // 삭제된 주제도 찾는다 (경기 중에 주제가 삭제돼도 카드는 만들어야 하므로)
    Optional<String> getCategoryNameByTopicId(long topicId);

}