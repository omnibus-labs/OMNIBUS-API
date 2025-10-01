package com.omnibus.domain.common.converter;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.infra.exception.InternalServerErrorException;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;

@Converter(autoApply = true)
@Component
@RequiredArgsConstructor
public class MapAttributeConverter implements AttributeConverter<Map<String,Object>, String>{

    private final ObjectMapper objectMapper;

    @Override
    public String convertToDatabaseColumn(Map<String, Object> attribute) {
        try {
            if(Objects.isNull(attribute) || attribute.isEmpty()){return new String();}
            return objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new InternalServerErrorException("예기지 않은 오류가 발생했습니다.");
        }
    }

    @Override
    public Map<String, Object> convertToEntityAttribute(String dbData) {
        try {
            if(Objects.isNull(dbData) || dbData.isEmpty()){return Collections.emptyMap();}
            return objectMapper.readValue(dbData, new TypeReference<Map<String,Object>>() {});

        } catch (JsonProcessingException e) {
            throw new InternalServerErrorException("예기지 않은 오류가 발생했습니다.");
        }
    }

}
