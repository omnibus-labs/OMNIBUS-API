package com.omnibus.infrastructure.validator;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import org.springframework.stereotype.Component;

import com.omnibus.core.annotation.ExistDoorDecoration;
import com.omnibus.infrastructure.persistence.door.decoration.DoorDecorationRepository;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class ExistDoorDecorationValidator implements ConstraintValidator<ExistDoorDecoration, Object>{

    private final DoorDecorationRepository doorDecorationRepository;
    
    private ExistDoorDecoration existDoorDecoration;

    @Override
    public void initialize(ExistDoorDecoration existDoorDecoration) {
        this.existDoorDecoration = existDoorDecoration;
	}

    @Override
    public boolean isValid(Object doorDecorationId, ConstraintValidatorContext context) {

        context.disableDefaultConstraintViolation();

        context.buildConstraintViolationWithTemplate(existDoorDecoration.message())
               .addConstraintViolation();

        if(Objects.isNull(doorDecorationId)){
            return true;
        }

        if(doorDecorationId instanceof String convertStringDoorDecorationId){
            try{
                return doorDecorationRepository.existsById(UUID.fromString(convertStringDoorDecorationId));
            }
            catch(Exception exception){
                return false;
            }
        }
        else if(doorDecorationId instanceof Collection<?> convertListDoorDecorationIds){
            if(convertListDoorDecorationIds.isEmpty()){
                return true;
            }

            List<String> listDoorDecorationIds = convertListDoorDecorationIds.stream().map(Object::toString).toList();
            
            try{
                List<UUID> convertUUids = listDoorDecorationIds.stream().map(UUID::fromString).toList();
                return doorDecorationRepository.existsByIdIn(convertUUids);
            }
            catch(Exception exception){
                return false;
            }
        }

        context.buildConstraintViolationWithTemplate("지원하지 않는 타입입니다.")
               .addConstraintViolation();
        return false;
    }

}
