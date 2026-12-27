package com.test.mcdonald.admin.service;

import com.test.mcdonald.admin.dto.UserAdminReadResult;
import com.test.mcdonald.admin.entity.User;
import com.test.mcdonald.admin.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class UserService {

    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public List<UserAdminReadResult> getAllUser() {
        return userMapper.selectList(null).stream()
                .map(this::toUserAdminReadResult)
                .toList();
    }

    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    public int editUser(User user) {
        user.setUpdateTime(LocalDateTime.now());
        return userMapper.updateById(user);
    }

    public UserAdminReadResult toUserAdminReadResult(User user) {
        UserAdminReadResult result = new UserAdminReadResult();
        result.setId(user.getId());
        result.setUsername(user.getUsername());
        result.setPhone(user.getPhone());
        result.setGender(user.getGender());
        result.setAddress(user.getAddress());
        result.setBalance(user.getBalance());
        return result;
    }
}