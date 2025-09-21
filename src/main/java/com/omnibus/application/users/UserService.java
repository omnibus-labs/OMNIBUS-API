package com.omnibus.application.users;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.core.users.UsersUtil;
import com.omnibus.domain.users.Users;
import com.omnibus.infra.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;

    public Users createDummyUser(){
        return userRepository.save(UsersUtil.createDummyUser());
    }

    public List<Users> findUsers(){
        return userRepository.findAll();
    }

}
