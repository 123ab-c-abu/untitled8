package com.campus.forum.vo;

import com.campus.forum.entity.Comment;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class CommentVO extends Comment {
    private String authorNickname;
    private String replyToNickname;
}