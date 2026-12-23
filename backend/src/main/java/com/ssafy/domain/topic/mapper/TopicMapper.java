package com.ssafy.domain.topic.mapper;

import com.ssafy.domain.topic.model.Topic;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TopicMapper {
    int createTopic(Topic topic);
    List<Topic> getTopicsByCategoryId(long categoryId);
    Optional<Topic> getTopicById(long id);
    Optional<Topic> getRandomTopicByCategoryId(long categoryId);
}