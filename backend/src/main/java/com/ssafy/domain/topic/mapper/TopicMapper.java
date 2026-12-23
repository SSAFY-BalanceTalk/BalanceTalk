package com.ssafy.domain.topic.mapper;

import com.ssafy.domain.topic.model.Topic;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TopicMapper {
    int createTopic(Topic topic);
    // 삭제된 주제는 바꾸지 않고 0을 돌려준다.
    int updateTopic(@Param("id") long id, @Param("topic") Topic topic);
    int deleteTopic(long id);
    // 이 주제를 골라 둔 방을 랜덤 선택으로 되돌린다.
    int clearSelectedTopic(long topicId);
    List<Topic> getTopicsByCategoryId(long categoryId);
    Optional<Topic> getTopicById(long id);
    Optional<Topic> getRandomTopicByCategoryId(long categoryId);
}