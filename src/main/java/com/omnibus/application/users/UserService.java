package com.omnibus.application.users;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.core.users.UsersUtil;
import com.omnibus.domain.door.Door;
import com.omnibus.domain.users.Users;
import com.omnibus.infra.exception.BadRequestException;
import com.omnibus.infra.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public Users createDummyUser(){
        return userRepository.save(UsersUtil.createDummyUser());
    }

    public List<Users> findUsers(){
        return userRepository.findAll();
    }

    @Transactional
    public Users updateUser(final Users user){
        return userRepository.save(user);
    }

    public Users findUser(final String userId){
        try{
            return userRepository.findById(UUID.fromString(userId)).orElseThrow(() -> new BadRequestException("등록된 사용자가 아닙니다."));
        }
        catch(Exception exception){
            exception.printStackTrace();
            throw new BadRequestException("올바른 ID 형식이 아닙니다.");
        }
    }

    @Transactional
    public Users setRelationShip(final Users users, final Door door){
        users.setRelationShip(door);
        updateUser(users);
        return users;
    }
   

}
