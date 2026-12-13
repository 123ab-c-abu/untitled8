package com.campus.forum.controller;

import com.campus.forum.common.Result;
import com.campus.forum.entity.Post;
import com.campus.forum.mapper.PostMapper;
import com.campus.forum.service.AiService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/ai")
public class AiController {

    private final AiService aiService;
    private final PostMapper postMapper;

    public AiController(AiService aiService, PostMapper postMapper) {
        this.aiService = aiService;
        this.postMapper = postMapper;
    }

    /** 生成回复草稿，前端填入评论输入框 */
    @PostMapping("/reply-draft/{postId}")
    public Result<String> replyDraft(@PathVariable Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null || post.getStatus() != 1) {
            return Result.error(404, "帖子不存在");
        }
        return Result.success(aiService.generateReply(post.getTitle(), post.getContent()));
    }

    /** 根据关键词生成帖子正文 */
    @PostMapping("/generate-post")
    public Result<String> generatePost(@RequestBody Map<String, String> request) {
        String title = request.getOrDefault("title", "");
        String keywords = request.getOrDefault("keywords", "");
        if (keywords.trim().isEmpty()) {
            return Result.error(400, "请先输入关键词");
        }
        return Result.success(aiService.generatePostContent(title, keywords));
    }
}