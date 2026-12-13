package com.campus.forum.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.common.BusinessException;
import com.campus.forum.common.Result;
import com.campus.forum.entity.Board;
import com.campus.forum.entity.Comment;
import com.campus.forum.entity.Post;
import com.campus.forum.entity.Report;
import com.campus.forum.entity.User;
import com.campus.forum.mapper.BoardMapper;
import com.campus.forum.mapper.CommentMapper;
import com.campus.forum.mapper.PostMapper;
import com.campus.forum.mapper.ReportMapper;
import com.campus.forum.mapper.UserMapper;
import com.campus.forum.vo.PostVO;
import com.campus.forum.vo.ReportVO;
import com.campus.forum.vo.UserVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 管理后台：用户/帖子/版块/举报/统计。
 * 管理端为简单 CRUD，Controller 直接调用 Mapper，避免过度分层。
 */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    public record BoardRequest(@NotBlank @Size(max = 50) String name,
                               @Size(max = 200) String description,
                               Integer sortOrder) {
    }

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final BoardMapper boardMapper;
    private final CommentMapper commentMapper;
    private final ReportMapper reportMapper;

    public AdminController(UserMapper userMapper, PostMapper postMapper,
                           BoardMapper boardMapper, CommentMapper commentMapper,
                           ReportMapper reportMapper) {
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.boardMapper = boardMapper;
        this.commentMapper = commentMapper;
        this.reportMapper = reportMapper;
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new BusinessException(403, "仅管理员可操作");
        }
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats(@RequestAttribute String role) {
        requireAdmin(role);
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("userCount", userMapper.selectCount(null));
        stats.put("postCount", postMapper.selectCount(null));
        stats.put("commentCount", commentMapper.selectCount(null));
        stats.put("pendingReportCount", reportMapper.selectCount(
                new LambdaQueryWrapper<Report>().eq(Report::getStatus, 0)));
        return Result.success(stats);
    }

    @GetMapping("/users")
    public Result<IPage<UserVO>> users(@RequestAttribute String role,
                                       @RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) String keyword) {
        requireAdmin(role);
        return Result.success(userMapper.selectUserPage(new Page<>(page, size), keyword));
    }

    @PutMapping("/users/{id}/toggle")
    public Result<Void> toggleUser(@RequestAttribute String role, @PathVariable Long id) {
        requireAdmin(role);
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(404, "用户不存在");
        }
        user.setStatus(user.getStatus() != null && user.getStatus() == 1 ? 0 : 1);
        userMapper.updateById(user);
        return Result.success();
    }

    @GetMapping("/posts")
    public Result<IPage<PostVO>> posts(@RequestAttribute String role,
                                       @RequestParam(defaultValue = "1") int page,
                                       @RequestParam(defaultValue = "10") int size,
                                       @RequestParam(required = false) Integer status) {
        requireAdmin(role);
        return Result.success(postMapper.selectAdminPostPage(new Page<>(page, size), status));
    }

    @PutMapping("/posts/{id}/top")
    public Result<Void> toggleTop(@RequestAttribute String role, @PathVariable Long id) {
        requireAdmin(role);
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "帖子不存在");
        }
        post.setIsTop(post.getIsTop() != null && post.getIsTop() == 1 ? 0 : 1);
        postMapper.updateById(post);
        return Result.success();
    }

    @PutMapping("/posts/{id}/essence")
    public Result<Void> toggleEssence(@RequestAttribute String role, @PathVariable Long id) {
        requireAdmin(role);
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException(404, "帖子不存在");
        }
        post.setIsEssence(post.getIsEssence() != null && post.getIsEssence() == 1 ? 0 : 1);
        postMapper.updateById(post);
        return Result.success();
    }

    @PostMapping("/boards")
    public Result<Void> createBoard(@RequestAttribute String role,
                                    @Valid @RequestBody BoardRequest request) {
        requireAdmin(role);
        Board board = new Board();
        board.setName(request.name());
        board.setDescription(request.description());
        board.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        boardMapper.insert(board);
        return Result.success();
    }

    @PutMapping("/boards/{id}")
    public Result<Void> updateBoard(@RequestAttribute String role, @PathVariable Long id,
                                    @Valid @RequestBody BoardRequest request) {
        requireAdmin(role);
        Board board = boardMapper.selectById(id);
        if (board == null) {
            throw new BusinessException(404, "版块不存在");
        }
        board.setName(request.name());
        board.setDescription(request.description());
        board.setSortOrder(request.sortOrder() == null ? 0 : request.sortOrder());
        boardMapper.updateById(board);
        return Result.success();
    }

    @DeleteMapping("/boards/{id}")
    public Result<Void> deleteBoard(@RequestAttribute String role, @PathVariable Long id) {
        requireAdmin(role);
        Long postCount = postMapper.selectCount(
                new LambdaQueryWrapper<Post>().eq(Post::getBoardId, id).ne(Post::getStatus, 3));
        if (postCount > 0) {
            throw new BusinessException("该版块下还有帖子，不能删除");
        }
        boardMapper.deleteById(id);
        return Result.success();
    }

    @GetMapping("/reports")
    public Result<IPage<ReportVO>> reports(@RequestAttribute String role,
                                           @RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        requireAdmin(role);
        return Result.success(reportMapper.selectReportPage(new Page<>(page, size)));
    }

    /** action = delete 删除被举报内容；action = reject 驳回举报 */
    @PutMapping("/reports/{id}")
    public Result<Void> handleReport(@RequestAttribute String role, @PathVariable Long id,
                                     @RequestParam String action) {
        requireAdmin(role);
        Report report = reportMapper.selectById(id);
        if (report == null || report.getStatus() != 0) {
            throw new BusinessException("举报不存在或已处理");
        }
        if ("delete".equals(action)) {
            if ("POST".equals(report.getTargetType())) {
                Post post = postMapper.selectById(report.getTargetId());
                if (post != null) {
                    post.setStatus(3);
                    postMapper.updateById(post);
                }
            } else {
                Comment comment = commentMapper.selectById(report.getTargetId());
                if (comment != null) {
                    comment.setStatus(3);
                    commentMapper.updateById(comment);
                }
            }
            report.setStatus(1);
        } else {
            report.setStatus(2);
        }
        reportMapper.updateById(report);
        return Result.success();
    }
}