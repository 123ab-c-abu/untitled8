package com.campus.forum.vo;

import com.campus.forum.entity.Board;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class BoardVO extends Board {
    private Long postCount;
}