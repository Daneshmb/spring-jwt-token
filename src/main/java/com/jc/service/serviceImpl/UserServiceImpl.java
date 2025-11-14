package com.jc.service.serviceImpl;

import com.jc.repository.UserRepository;
import com.jc.dto.UserInfoDto;
import com.jc.entity.User;
import com.jc.service.UserInfoDetails;
import com.jc.service.UserService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService , UserDetailsService {
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private ModelMapper modelMapper;
    @Override
    public String addUser(UserInfoDto userInfoDto) {
       User user = User.builder()
                .id(userInfoDto.getId())
                .name(userInfoDto.getName())
                .password(passwordEncoder.encode(userInfoDto.getPassword()))
                .email(userInfoDto.getEmail())
                .roles(userInfoDto.getRoles()).build();

    userRepository.save(user);
        return "User has been created Successfully...!";
    }

    @Override
    public Optional<User> findUser(String name) {
        return userRepository.findByName(name);
    }

    @Override
    public List<UserInfoDto> fetchAll() {
        List<User> userList = userRepository.findAll();

        List<UserInfoDto> voList = userList.stream().map(userInfoDto -> modelMapper.map(userInfoDto,UserInfoDto.class)).collect(Collectors.toList());

        return voList;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<User> userDetail = userRepository.findByName(username);

        // Converting userDetail to UserDetails
        return userDetail.map(UserInfoDetails::new)
                .orElseThrow(() -> new UsernameNotFoundException("User not found " + username));
    }
}

