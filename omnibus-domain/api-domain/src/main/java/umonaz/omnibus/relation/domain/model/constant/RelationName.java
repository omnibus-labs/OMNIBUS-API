package umonaz.omnibus.relation.domain.model.constant;

import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonCreator;
// import com.omnibus.infrastructure.exception.BadRequestException;

import lombok.Getter;

@Getter
public enum RelationName {

    FRIEND("friend", "친구"),
    COLLEAGUE("colleague", "동료"),
    FAMILY("family","가족");

    private final String relationName;
    private final String description;

    RelationName(final String relationName, final String description){
        this.relationName = relationName;
        this.description = description;
    }

    public static RelationName of(final String reqRelationName){
        return Stream.of(values())
                     .filter(relationName -> relationName.getRelationName().equalsIgnoreCase(reqRelationName))
                     .findAny()
                     .orElseThrow(() -> new UnsupportedOperationException("해당 값은 지원하지 않습니다!"));
    }

    @JsonCreator
    public static RelationName execute(final String relationName){
        return RelationName.of(relationName);
    }

}
