package com.omnibus.domain.door.decoration.variant;

import java.io.Serializable;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.ToString;

@AllArgsConstructor(access = lombok.AccessLevel.PUBLIC)
@NoArgsConstructor(access = lombok.AccessLevel.PROTECTED)
@Getter
@Builder
@EqualsAndHashCode
@ToString
public class VariantId implements Serializable {

    private UUID handleId;

    private UUID imageId;
}
