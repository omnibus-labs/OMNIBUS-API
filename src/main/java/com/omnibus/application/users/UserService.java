package com.omnibus.application.users;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Function;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.omnibus.core.users.UsersProvider;
import com.omnibus.domain.users.Users;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.persistence.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public Users createDummyUser(){
        return userRepository.save(UsersProvider.createDummyUser());
    }

    @Transactional
    public Users updateUser(final Users user){
        return userRepository.save(user);
    }

    public List<Users> findUsers(final String userId, Pageable pageable){
        ArrayList<Users> users = new ArrayList<>();
        users.add(findUser(userId));
        users.addAll(userRepository.findAllByIdNot(UUID.fromString(userId), pageable).getContent());
        return users;
    }

    public List<Users> findUsers(List<UUID> ids){
        return userRepository.findByIdIn(ids);
    }

    public <T> T findUsers(List<UUID> ids, Function<List<Users>, T> users){
        return users.apply(findUsers(ids));
    }

    public List<Users> findUsers(){
        return userRepository.findAll();
    }

    public Users findUser(final String userId){
        return userRepository.findById(UUID.fromString(userId))
                             .orElseThrow(() -> new BadRequestException("등록된 사용자가 아닙니다."));
    }

   

}
