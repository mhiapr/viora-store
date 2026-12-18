package ir.platform.iam.api;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface SmokeTestMapper {

    SmokeTestMapper INSTANCE = Mappers.getMapper(SmokeTestMapper.class);

    SmokeTestMapperResult toResult(String value);

    record SmokeTestMapperResult(String value) {
    }
}
