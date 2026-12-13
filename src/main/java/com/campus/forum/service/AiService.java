package com.campus.forum.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * 唯一的 AI 能力入口：
 * 1. auditPost          发帖审核，内置敏感词初筛 + AI 语义审核，失败降级放行
 * 2. generateReply      生成回复草稿，失败返回空串
 * 3. generatePostContent 根据关键词生成帖子正文
 */
@Service
public class AiService {

    private static final Logger log = LoggerFactory.getLogger(AiService.class);

    /**
     * 校园论坛基础敏感词库（覆盖学术违规、违法、低俗、广告等）
     * 第一道防线：命中直接拦截，无需消耗 AI Token
     */
    private static final Set<String> SENSITIVE_WORDS = Set.of(
            // 学术违规
            "代考", "代课", "代写", "替考", "找枪手", "卖答案", "考试包过", "论文代写", "代刷网课",
            // 违法违规
            "赌博", "博彩", "网赌", "违禁药品", "迷药", "枪支", "毒品", "办假证", "发票代开", "洗钱",
            // 色情低俗
            "裸聊", "约炮", "卖淫", "招嫖", "色情", "成人电影", "黄片", "一夜情",
            // 恶意广告与诈骗
            "刷单", "打字赚钱", "贷款秒批", "花呗套现", "信用卡套现", "刷赞", "买粉", "代提现",
            // 网贷与灰产
            "裸贷", "校园贷", "高利贷", "套现", "洗白", "水军",
            // 暴力与攻击
            "砍人", "买刀", "报复", "弄死你", "人肉搜索"
    );

    private final OkHttpClient httpClient = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build();

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${deepseek.api-key}")
    private String apiKey;
    @Value("${deepseek.base-url}")
    private String baseUrl;
    @Value("${deepseek.model}")
    private String model;

    /**
     * 审核结果内部类
     */
    public record AuditResult(boolean passed, String reason) {
        public static AuditResult pass() {
            return new AuditResult(true, null);
        }
        public static AuditResult reject(String reason) {
            return new AuditResult(false, reason);
        }
    }

    /**
     * 发帖审核：PASS 或 REJECT:原因；接口异常时降级放行，不阻塞业务
     */
    public AuditResult auditPost(String title, String content) {
        String fullText = title + "\n" + content;

        // 第一道防线：本地敏感词初筛（毫秒级，不消耗 Token）
        boolean hitSensitive = SENSITIVE_WORDS.stream().anyMatch(fullText::contains);
        if (hitSensitive) {
            return AuditResult.reject("内容包含违规关键词，请修改后重新提交");
        }

        // 第二道防线：大模型语义研判
        String systemPrompt = "你是高校校园论坛的内容审核员。判断帖子是否包含人身攻击、违法信息、"
                + "色情低俗、恶意广告、泄露他人隐私。只返回一行：PASS 或 REJECT:原因";
        String userPrompt = "标题：" + title + "\n内容：" + content;
        try {
            String reply = chat(systemPrompt, userPrompt);
            if (reply != null && reply.trim().startsWith("REJECT")) {
                String reason = reply.contains(":")
                        ? reply.substring(reply.indexOf(':') + 1).trim()
                        : "内容不符合社区规范";
                return AuditResult.reject(reason);
            }
            return AuditResult.pass();
        } catch (Exception e) {
            // 降级保护：AI 挂了不影响论坛正常发帖
            log.warn("AI审核调用失败，降级放行：{}", e.getMessage());
            return AuditResult.pass();
        }
    }

    /**
     * 生成一条候选回复，前端填入评论框由用户修改后发布
     */
    public String generateReply(String postTitle, String postContent) {
        String systemPrompt = "你是校园论坛的热心同学，回复要友好、具体、不超过100字。";
        String userPrompt = "帖子标题：" + postTitle + "\n帖子内容：" + postContent + "\n请写一条回复：";
        try {
            String reply = chat(systemPrompt, userPrompt);
            return reply == null ? "" : reply.trim();
        } catch (Exception e) {
            log.warn("AI生成回复失败：{}", e.getMessage());
            return ""; // 前端为空时提示“AI暂时不可用”
        }
    }

    /**
     * 根据用户输入的关键词，生成完整的帖子内容
     */
    /**
     * 根据用户输入的关键词，生成完整的帖子内容（强调简洁）
     */
    public String generatePostContent(String title, String keywords) {
        // 修改了提示词，强制要求字数少、口语化、接地气
        String systemPrompt = "你是一个真实的大学生。请根据提供的标题和关键词，写一段非常简短、口语化的帖子正文。"
                + "要求：总字数控制在50字以内，直接表达核心观点即可，不要分段，不要客套话，可以直接输出正文。";
        String userPrompt = "帖子标题：" + title + "\n核心关键词：" + keywords;
        try {
            String reply = chat(systemPrompt, userPrompt);
            return reply == null ? "" : reply.trim();
        } catch (Exception e) {
            log.warn("AI生成帖子失败：{}", e.getMessage());
            return "";
        }
    }

    /**
     * 通用对话调用，OpenAI 兼容协议
     */
    private String chat(String systemPrompt, String userPrompt) throws IOException {
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of("role", "system", "content", systemPrompt),
                        Map.of("role", "user", "content", userPrompt)
                ),
                "temperature", 0.7,
                "max_tokens", 500
        );

        // 注意：这里的路径没有 /v1。如果你用回 DeepSeek，请改成 baseUrl + "/v1/chat/completions"
        Request request = new Request.Builder()
                .url(baseUrl + "/chat/completions")
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .post(RequestBody.create(objectMapper.writeValueAsString(body),
                        MediaType.parse("application/json")))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful() || response.body() == null) {
                throw new IOException("AI接口HTTP " + response.code());
            }
            JsonNode root = objectMapper.readTree(response.body().string());
            return root.path("choices").get(0).path("message").path("content").asText();
        }
    }
}