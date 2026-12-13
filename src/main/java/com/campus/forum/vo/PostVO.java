package com.campus.forum.vo;

import com.campus.forum.entity.Post;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PostVO extends Post {
    private String authorNickname;
    private String authorAvatar;
    private String boardName;
}