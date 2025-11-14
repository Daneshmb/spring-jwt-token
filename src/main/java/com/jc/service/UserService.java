package com.jc.service;

import com.jc.dto.UserInfoDto;
import com.jc.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserService {

    public String addUser(UserInfoDto userInfoDto);
    public Optional<User> findUser(String name);

    public List<UserInfoDto> fetchAll();
}
