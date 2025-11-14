package com.omnibus.application.users.usecase;

import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.omnibus.domain.users.Users;
import com.omnibus.infrastructure.exception.BadRequestException;
import com.omnibus.infrastructure.persistence.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class GetUserForRoomUseCase {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Users execute(final UUID userId){
        return userRepository.findForRoomById(userId)
                             .orElseThrow(() -> new BadRequestException("등록된 사용자가 아닙니다."));
    }

}
