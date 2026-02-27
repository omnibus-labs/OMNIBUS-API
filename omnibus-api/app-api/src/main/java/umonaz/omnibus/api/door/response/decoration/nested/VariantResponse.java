package umonaz.omnibus.api.door.response.decoration.nested;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.decoration.domain.model.vo.HandleVariant;

@Getter
@RequiredArgsConstructor
@Builder
public final class VariantResponse {

    @JsonProperty(value = "name")
    private final String slot;

    private final String imageUrl;

    public static VariantResponse of(final HandleVariant variant){
        return VariantResponse.builder()
                              .slot(variant.getSlot())
                              .imageUrl(variant.getImage().getFullURI())
                              .build();
    }
}
