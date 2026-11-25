package com.graduate.service;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.graduate.entity.SysUser;
import com.graduate.mapper.SysUserMapper;
import com.graduate.utils.JwtUtils;
import org.springframework.stereotype.Service;
import javax.annotation.Resource;
import java.security.MessageDigest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 系统用户服务类
 */
@Service
public class SysUserService {
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private JwtUtils jwtUtils;

    /** 用户登录 */
    public Map<String, Object> login(String username, String password) {
        SysUser user = sysUserMapper.selectByUsername(username);
        if (user == null) {
            return null;
        }
        String encryptedPwd = sha256(password);
        if (!encryptedPwd.equals(user.getPassword())) {
            return null;
        }
        if (user.getStatus() == 0) {
            Map<String, Object> result = new HashMap<>();
            result.put("error", "账号待审核");
            return result;
        }
        if (user.getStatus() == 2) {
            Map<String, Object> result = new HashMap<>();
            result.put("error", "账号已被禁用");
            return result;
        }
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), user.getRoleKey());
        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    /** 用户注册 */
    public int register(SysUser user) {
        SysUser existing = sysUserMapper.selectByUsername(user.getUsername());
        if (existing != null) {
            return -1; // 用户名已存在
        }
        user.setPassword(sha256(user.getPassword()));
        return sysUserMapper.insert(user);
    }

    /** 分页条件查询用户 */
    public PageInfo<SysUser> getByCondition(String realName, Long roleId, Integer status, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.selectByCondition(realName, roleId, status);
        return new PageInfo<>(list);
    }

    /** 查询所有用户 */
    public List<SysUser> getAll() {
        return sysUserMapper.selectAll();
    }

    /** 根据ID查询用户 */
    public SysUser getById(Long id) {
        return sysUserMapper.selectById(id);
    }

    /** 根据用户名查询用户 */
    public SysUser getByUsername(String username) {
        return sysUserMapper.selectByUsername(username);
    }

    /** 查询待审核用户 */
    public PageInfo<SysUser> getByStatus(Integer status, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysUser> list = sysUserMapper.selectByStatus(status);
        return new PageInfo<>(list);
    }

    /** 新增用户 */
    public int add(SysUser user) {
        user.setPassword(sha256(user.getPassword()));
        return sysUserMapper.insert(user);
    }

    /** 修改用户信息 */
    public int update(SysUser user) {
        return sysUserMapper.update(user);
    }

    /** 删除用户 */
    public int delete(Long id) {
        return sysUserMapper.deleteById(id);
    }

    /** 修改密码 */
    public int updatePassword(Long id, String oldPassword, String newPassword) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null || !sha256(oldPassword).equals(user.getPassword())) {
            return -1;
        }
        return sysUserMapper.updatePassword(id, sha256(newPassword));
    }

    /** 更新头像 */
    public int updateAvatar(Long id, String avatar) {
        return sysUserMapper.updateAvatar(id, avatar);
    }

    /** 审核用户（更新状态） */
    public int updateStatus(Long id, Integer status) {
        return sysUserMapper.updateStatus(id, status);
    }

    /** SHA-256加密 */
    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(input.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException("SHA-256加密失败", e);
        }
    }
}
