package com.music.music_app.service.impl;

import com.music.music_app.entity.AiGenerationRecord;
import com.music.music_app.repository.AiGenerationRecordRepository;
import com.music.music_app.service.AiService;
import com.music.music_app.vo.AiGenerationRecordVO;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AiServiceImpl implements AiService {

    private final AiGenerationRecordRepository aiGenerationRecordRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    // Python AI服务地址（后续配置到application.properties）
    private static final String AI_SERVICE_BASE_URL = "http://localhost:5001";

    @Override
    public String generatePlaylist(String description, Long userId) {
        // 构建prompt
        String prompt = "根据描述【" + description + "】推荐歌曲，返回JSON格式包含songIds数组";
        
        // 记录生成请求
        AiGenerationRecord record = new AiGenerationRecord();
        record.setUserId(userId);
        record.setGenType("playlist");
        record.setInputPrompt(prompt);
        record.setStatus("processing");
        record.setCreatedAt(LocalDateTime.now());
        aiGenerationRecordRepository.save(record);
        
        try {
            // 调用Python AI服务
            Map<String, String> request = new HashMap<>();
            request.put("description", description);
            
            String result = restTemplate.postForObject(
                    AI_SERVICE_BASE_URL + "/api/generate-playlist",
                    request,
                    String.class
            );
            
            // 更新记录
            record.setOutputResult(result);
            record.setStatus("completed");
            record.setCompletedAt(LocalDateTime.now());
            aiGenerationRecordRepository.save(record);
            
            return result;
        } catch (Exception e) {
            record.setStatus("failed");
            record.setErrorMsg(e.getMessage());
            aiGenerationRecordRepository.save(record);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage());
        }
    }

    @Override
    public String generateLyrics(String theme, Long userId) {
        String prompt = "以【" + theme + "】为主题，生成一首歌词";
        
        AiGenerationRecord record = new AiGenerationRecord();
        record.setUserId(userId);
        record.setGenType("lyrics");
        record.setInputPrompt(prompt);
        record.setStatus("processing");
        record.setCreatedAt(LocalDateTime.now());
        aiGenerationRecordRepository.save(record);
        
        try {
            Map<String, String> request = new HashMap<>();
            request.put("theme", theme);
            
            String result = restTemplate.postForObject(
                    AI_SERVICE_BASE_URL + "/api/generate-lyrics",
                    request,
                    String.class
            );
            
            record.setOutputResult("{\"lyrics\":\"" + result + "\"}");
            record.setStatus("completed");
            record.setCompletedAt(LocalDateTime.now());
            aiGenerationRecordRepository.save(record);
            
            return result;
        } catch (Exception e) {
            record.setStatus("failed");
            record.setErrorMsg(e.getMessage());
            aiGenerationRecordRepository.save(record);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage());
        }
    }

    @Override
    public String chatWithAi(String message, Long userId) {
        String prompt = message;
        
        AiGenerationRecord record = new AiGenerationRecord();
        record.setUserId(userId);
        record.setGenType("chat");
        record.setInputPrompt(prompt);
        record.setStatus("processing");
        record.setCreatedAt(LocalDateTime.now());
        aiGenerationRecordRepository.save(record);
        
        try {
            Map<String, String> request = new HashMap<>();
            request.put("message", message);
            
            String result = restTemplate.postForObject(
                    AI_SERVICE_BASE_URL + "/api/chat",
                    request,
                    String.class
            );
            
            record.setOutputResult("{\"response\":\"" + result + "\"}");
            record.setStatus("completed");
            record.setCompletedAt(LocalDateTime.now());
            aiGenerationRecordRepository.save(record);
            
            return result;
        } catch (Exception e) {
            record.setStatus("failed");
            record.setErrorMsg(e.getMessage());
            aiGenerationRecordRepository.save(record);
            throw new RuntimeException("AI服务调用失败: " + e.getMessage());
        }
    }

    @Override
    public List<AiGenerationRecordVO> getGenerationHistory(Long userId) {
        List<AiGenerationRecord> records = aiGenerationRecordRepository
                .findByUserIdOrderByCreatedAtDesc(userId);
        
        return records.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    private AiGenerationRecordVO convertToVO(AiGenerationRecord record) {
        AiGenerationRecordVO vo = new AiGenerationRecordVO();
        BeanUtils.copyProperties(record, vo);
        return vo;
    }
}
