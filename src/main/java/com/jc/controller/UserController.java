package com.jc.controller;

import com.jc.dto.AuthRequestDto;
import com.jc.dto.TokenRefreshRequest;
import com.jc.dto.UserInfoDto;
import com.jc.entity.RefreshToken;
import com.jc.entity.User;
import com.jc.response.JwtResponse;
import com.jc.response.ResponseDto;
import com.jc.response.TokenRefreshResponse;
import com.jc.service.RefreshTokenService;
import com.jc.service.TokenBlockList;
import com.jc.service.UserService;
import com.jc.utils.JwtService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.autoconfigure.observation.ObservationProperties;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/api/auth/v1")
@Slf4j
public class UserController {

    Logger logger = LoggerFactory.getLogger(UserController.class);
    @Autowired
    private UserService userService;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private JwtService jwtService;
    @Autowired
    private TokenBlockList tokenBlockList;
    @Autowired
    private RefreshTokenService refreshTokenService;



    @GetMapping(value = "/welcome")
    public ResponseEntity<String> welcomeUser(){
        return new ResponseEntity<>("Welcome this endpoint is not secure" , HttpStatus.OK);
    }
    @PostMapping(value = "/signUp")
    public ResponseEntity<String> createUser(@RequestBody UserInfoDto userInfoDto){
        String response = userService.addUser(userInfoDto);
    return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    @PostMapping(value = "/login")
    public ResponseEntity<JwtResponse> loginUser(@RequestBody AuthRequestDto authRequestDto){
       logger.info("====inside loginUSer endpoint==="+authRequestDto.getUsername());

     // ResponseDto responseDto =  new ResponseDto();

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        authRequestDto.getUsername(),authRequestDto.getPassword()));

        if(authentication.isAuthenticated()){
            String token = jwtService.generateToken(authRequestDto.getUsername());
            String userName = jwtService.extractUsername(token);
            Optional<User> user = userService.findUser(userName);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.get().getId());
            return ResponseEntity.ok(new JwtResponse(token, refreshToken.getToken(), user.get().getId(),
                    user.get().getName(), user.get().getEmail(), user.get().getRoles()));
        }
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @PostMapping("/refreshtoken")
    @PreAuthorize("hasAnyRole('ROLE_USER','ROLE_ADMIN')")
    public ResponseEntity<?> refreshtoken(@Valid @RequestBody TokenRefreshRequest request) {
        String requestRefreshToken = request.getRefreshToken();

        return refreshTokenService.findByToken(requestRefreshToken)
                .map(refreshTokenService::verifyExpiration)
                .map(RefreshToken::getUser)
                .map(user -> {
                    String token = jwtService.extractUsername(user.getName());
                    return ResponseEntity.ok(new TokenRefreshResponse(token, requestRefreshToken));
                })
                .orElseThrow(() -> new RuntimeException("Refresh token is not in database!"));
    }

    @GetMapping("/user/userProfile")
    @PreAuthorize("hasAnyRole('ROLE_USER','ROLE_ADMIN')")
    public String userProfile() {
        logger.info("====inside userProfile endpoint===");
        return "Welcome to User Profile";
    }

    @GetMapping("/admin/adminProfile")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public String adminProfile() {

        return "Welcome to Admin Profile";
    }

    @GetMapping(value = "/admin/all")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<UserInfoDto>> getAllUsers(){
        logger.info("====inside adminProfile endpoint===");

        List<UserInfoDto> resList = userService.fetchAll();
        return new ResponseEntity<>(resList,HttpStatus.OK);
    }
    @PostMapping(value = "/logout")
    @PreAuthorize("hasAnyRole('ROLE_USER','ROLE_ADMIN')")
    public ResponseEntity<String> logout(HttpServletRequest httpServletRequest){

        String authorizationHeader = httpServletRequest.getHeader("Authorization");

        // Check if the Authorization header is not null and starts with "Bearer "
        if (StringUtils.hasText(authorizationHeader) && authorizationHeader.startsWith("Bearer ")) {
            // Extract the JWT token (remove "Bearer " prefix)
            String token = authorizationHeader.substring(7);

            tokenBlockList.addToBlacklist(token);
        }
        return ResponseEntity.ok("Logged out successfully...!");

    }
}
