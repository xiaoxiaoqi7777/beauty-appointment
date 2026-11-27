package com.lsy.beautyappointment.controller;

import com.lsy.beautyappointment.common.PageResult;
import com.lsy.beautyappointment.common.R;
import com.lsy.beautyappointment.service.UserService;
import com.lsy.beautyappointment.vo.UserVO;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 后台账号管理接口（总部）。
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** 账号分页列表，仅总部管理员可访问 */
    @GetMapping
    @PreAuthorize("hasRole('HEAD_ADMIN')")
    public R<PageResult<UserVO>> page(@RequestParam(defaultValue = "1") long pageNum,
                                      @RequestParam(defaultValue = "10") long pageSize,
                                      @RequestParam(required = false) String keyword,
                                      @RequestParam(required = false) String role,
                                      @RequestParam(required = false) Integer status) {
        return R.ok(userService.page(pageNum, pageSize, keyword, role, status));
    }
}
