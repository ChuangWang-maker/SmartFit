package com.speedyjob.smartfit.service.provider;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.speedyjob.smartfit.dto.SmartFitResult;
import com.speedyjob.smartfit.service.AnalysisProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * OpenAI Chat Completions 兼容接口 Provider。
 * 通过修改 application.properties 中的 ai.api.url 和 ai.model 可切换至任意兼容模型：
 *   - Claude（中转站）: api.aipaibox.com/v1/chat/completions + claude-sonnet-4-6
 *   - GPT-4o: api.openai.com/v1/chat/completions + gpt-4o
 *   - DeepSeek: api.deepseek.com/v1/chat/completions + deepseek-chat
 *   - Gemini: generativelanguage.googleapis.com/v1beta/openai/chat/completions + gemini-2.0-flash
 */
@Slf4j
@Service
public class OpenAiCompatibleProvider implements AnalysisProvider {

    private final RestTemplate restTemplate;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${ai.api.key}")
    private String apiKey;

    @Value("${ai.api.url}")
    private String apiUrl;

    @Value("${ai.model}")
    private String model;

    public OpenAiCompatibleProvider() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10_000);
        factory.setReadTimeout(120_000);
        this.restTemplate = new RestTemplate(factory);
    }

    @Override
    public SmartFitResult analyze(String jd, String resume) {
        if (jd == null || resume == null || jd.isBlank() || resume.isBlank()) {
            return error("JD 或简历内容为空");
        }

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("Authorization", "Bearer " + apiKey);

            // system prompt: 明确角色 + 严格 JSON 输出约束（用英文示例值防止模型把描述文字当内容）
            String systemPrompt = """
                    You are a strict technical interviewer. Analyze the match between the candidate's resume and the job description.
                    Respond with ONLY a valid JSON object. No markdown, no code blocks, no explanation text outside the JSON.
                    Required JSON schema (all fields mandatory):
                    {
                      "score": <integer 0-100, overall match score>,
                      "delta": <integer, estimated score increase if improvements applied>,
                      "reasoning": "<string, brief reasoning chain in Chinese>",
                      "confidenceScore": <float 0.0-1.0>,
                      "critique": "<string, critical feedback from interviewer perspective in Chinese>",
                      "missingSkills": ["<skill1>", "<skill2>"],
                      "improvementPatch": "<string, concrete resume improvement suggestions in Chinese>"
                    }
                    """;

            String userPrompt = "【职位描述 JD】\n" + jd + "\n\n【候选人简历】\n" + resume;

            Map<String, Object> body = Map.of(
                    "model", model,
                    "messages", List.of(
                            Map.of("role", "system", "content", systemPrompt),
                            Map.of("role", "user", "content", userPrompt)
                    )
            );

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(body, headers);

            log.info(">>> 调用 AI 接口 | 模型: {} | JD: {} 字 | 简历: {} 字", model, jd.length(), resume.length());
            Object response = restTemplate.postForObject(apiUrl, entity, Object.class);
            log.info(">>> AI 接口响应成功，开始解析 JSON...");

            if (!(response instanceof Map<?, ?> responseMap)) {
                throw new RuntimeException("API 返回非 Map 结构");
            }

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseMap.get("choices");
            @SuppressWarnings("unchecked")
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            String content = (String) message.get("content");

            // 防御性清洗：去除模型可能输出的 markdown 代码块包裹
            content = content.replaceAll("(?s)```json\\s*", "").replaceAll("(?s)```\\s*", "").trim();
            log.info(">>> 解析内容: {}", content);

            return mapper.readValue(content, SmartFitResult.class);

        } catch (Exception e) {
            log.error(">>> AI 分析失败: {}", e.getMessage(), e);
            return error("调用失败: " + e.getMessage());
        }
    }

    private SmartFitResult error(String msg) {
        return new SmartFitResult(0, 0, msg, 0.0, msg, List.of(), "请检查配置或重试");
    }
}
