package com.ssafy.domain.topic.mapper;

import com.ssafy.domain.topic.model.SuggestionStatus;
import com.ssafy.domain.topic.model.TopicSuggestion;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper
public interface TopicSuggestionMapper {
    int createSuggestion(TopicSuggestion suggestion);
    List<TopicSuggestion> getSuggestionsByUserId(long userId);
    List<TopicSuggestion> getPendingSuggestions();
    Optional<TopicSuggestion> getSuggestionById(long id);
    int countPendingByUserId(long userId);
    // 아직 검토하지 않은 제안만 바꾼다. 이미 검토했으면 0을 돌려준다.
    int review(@Param("id") long id, @Param("status") SuggestionStatus status, @Param("rejectReason") String rejectReason);
}
