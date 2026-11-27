package com.lsy.beautyappointment.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lsy.beautyappointment.common.PageResult;
import com.lsy.beautyappointment.entity.Store;
import com.lsy.beautyappointment.entity.SysUser;
import com.lsy.beautyappointment.mapper.StoreMapper;
import com.lsy.beautyappointment.mapper.SysUserMapper;
import com.lsy.beautyappointment.vo.UserVO;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 用户查询服务。
 *
 * <p>负责把 {@link SysUser} 转成前端安全的 {@link UserVO}，并提供总部端的账号分页查询。</p>
 */
@Service
public class UserService {

    private final SysUserMapper sysUserMapper;
    private final StoreMapper storeMapper;

    public UserService(SysUserMapper sysUserMapper, StoreMapper storeMapper) {
        this.sysUserMapper = sysUserMapper;
        this.storeMapper = storeMapper;
    }

    /** 单个用户转 VO，会按需查询门店名称 */
    public UserVO toVO(SysUser user) {
        String storeName = null;
        if (user.getStoreId() != null) {
            Store store = storeMapper.selectById(user.getStoreId());
            storeName = store == null ? null : store.getStoreName();
        }
        return UserVO.of(user, storeName);
    }

    /**
     * 账号分页查询（总部端）。
     *
     * @param keyword 账号或昵称模糊匹配，可为空
     * @param role    角色过滤，可为空
     * @param status  状态过滤，可为空
     */
    public PageResult<UserVO> page(long pageNum, long pageSize, String keyword, String role, Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = Wrappers.lambdaQuery();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword).or().like(SysUser::getNickname, keyword));
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getId);

        Page<SysUser> page = sysUserMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        Map<Long, String> storeNames = loadStoreNames(page.getRecords());
        List<UserVO> records = page.getRecords().stream()
                .map(user -> UserVO.of(user, storeNames.get(user.getStoreId())))
                .toList();
        return PageResult.of(page.getTotal(), page.getCurrent(), page.getSize(), records);
    }

    /** 批量取门店名称，避免列表查询出现 N+1 */
    private Map<Long, String> loadStoreNames(List<SysUser> users) {
        List<Long> storeIds = users.stream()
                .map(SysUser::getStoreId)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        if (storeIds.isEmpty()) {
            return Map.of();
        }
        return storeMapper.selectBatchIds(storeIds).stream()
                .collect(Collectors.toMap(Store::getId, Store::getStoreName, (a, b) -> a));
    }
}
