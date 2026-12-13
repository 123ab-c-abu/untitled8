package com.campus.forum.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.forum.entity.User;
import com.campus.forum.vo.UserVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    @Select("<script>"
            + "SELECT id, username, nickname, avatar_url, bio, role, status, created_at FROM sys_user "
            + "<where>"
            + "<if test='keyword != null and keyword != \"\"'>"
            + "username LIKE CONCAT('%', #{keyword}, '%') OR nickname LIKE CONCAT('%', #{keyword}, '%')"
            + "</if>"
            + "</where>"
            + "ORDER BY id DESC"
            + "</script>")
    IPage<UserVO> selectUserPage(Page<UserVO> page, @Param("keyword") String keyword);
}