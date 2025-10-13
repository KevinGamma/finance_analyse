package com.finance_analysis;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import com.finance_analysis.mapper.NewsAnalysisMapper;
import com.finance_analysis.mapper.UserMapper;
import com.finance_analysis.model.NewsAnalysisRecord;
import com.finance_analysis.model.User;

@SpringBootTest
@ActiveProfiles("test")
class NewsAnalysisMapperTest {

    @Autowired
    private NewsAnalysisMapper mapper;

    @Autowired
    private UserMapper userMapper;

    @Test
    void insertAndFetchRecent() {
        User user = new User();
        user.setUsername("news-mapper-user-" + System.nanoTime());
        user.setPasswordHash("hash");
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);

        NewsAnalysisRecord record = new NewsAnalysisRecord();
        record.setUserId(user.getId());
        record.setKeyword("AI");
        record.setRawResponse("{\"result\":\"ok\"}");
        record.setRequestedAt(LocalDateTime.now());

        mapper.insert(record);

        assertThat(record.getId()).as("generated id").isNotNull();

        List<NewsAnalysisRecord> recent = mapper.findRecent(user.getId(), 5);

        assertThat(recent).isNotEmpty();
        assertThat(recent.get(0).getKeyword()).isEqualTo("AI");
    }
}
