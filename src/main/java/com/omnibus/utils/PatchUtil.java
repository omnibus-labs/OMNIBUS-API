package com.omnibus.utils;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.omnibus.common.annotation.PropertyName;

import jakarta.persistence.Entity;

public class PatchUtil {

    /**
     * E: Entity, Dto: dto </br>
     * 엔티티와 dto를 받고 dto와 엔티티가 값이 다르면 리플랙션으로 처리
     * 나중에 MapStruct로 변경 예정
     * @param <E>
     * @param <DTO>
     * @param entity
     * @param dto
     * @return E
     */
    public static <E, DTO> E execute(E entity, DTO dto){
        if(entity.getClass().isAnnotationPresent(Entity.class)){
            List<Field> fields = Stream.of(dto.getClass().getDeclaredFields())
                                       .filter(field -> {
                                            field.setAccessible(true);
                                            try{
                                                return Objects.nonNull(field.get(dto));
                                            }
                                            catch(Exception exception){
                                                return false;
                                            }
                                       })
                                       .collect(Collectors.toList());
            
            fields.forEach(field -> {
                try {
                    field.setAccessible(true);
                    final String fieldName = field.isAnnotationPresent(PropertyName.class)? field.getAnnotation(PropertyName.class).value() : field.getName();

                    Field entityField = entity.getClass().getDeclaredField(fieldName);
                    entityField.setAccessible(true);
                    entityField.set(entity, field.get(dto));
                    
                } catch (Exception exception) {
                    // TODO Auto-generated catch block
                    exception.printStackTrace();
                    throw new IllegalArgumentException("예기치 못한 오류 발생");
                }
            });

            return entity;
        }
        else{
            throw new IllegalArgumentException("예기치 못한 오류 발생");
        }
    }
}
