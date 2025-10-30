package com.omnibus.domain.common.converter;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.omnibus.infrastructure.exception.InternalServerErrorException;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;
import lombok.RequiredArgsConstructor;

@Converter(autoApply = true)
@Component
@RequiredArgsConstructor
public class StringListAttributeConverter implements AttributeConverter<List<String>, String>{

    private final ObjectMapper objectMapper;

    @Override
    public String convertToDatabaseColumn(List<String> attribute) {
        try {
            if(Objects.isNull(attribute) || attribute.isEmpty()) { return new String();}
            return objectMapper.writeValueAsString(attribute);
        } catch (JsonProcessingException e) {
            throw new InternalServerErrorException("예기지 않은 오류가 발생했습니다.");
        }
    }

    @Override
    public List<String> convertToEntityAttribute(String dbData) {
        try{
            if(Objects.isNull(dbData) || dbData.isEmpty()) { return Collections.emptyList();}
            return objectMapper.readValue(dbData, new TypeReference<List<String>>() {});
        }
        catch (Exception e) {
            throw new InternalServerErrorException("예기지 않은 오류가 발생했습니다.");
        }
    }

}
