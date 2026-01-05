package umonaz.omnibus.api.interior.response.nested;

import java.util.List;
import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.variant.InteriorVariant;

@Getter
@RequiredArgsConstructor
@Builder
public final class VariantResponse {

    private final String type;

    private final String defaultOptionName;

    private final List<OptionResponse> options;

    public static VariantResponse of(final InteriorVariant variant){
        return VariantResponse.builder()
                              .type(variant.getType())
                              .defaultOptionName(variant.getDefaultOptionName())
                              .options(
                                variant.getOptions()
                                       .stream()
                                       .map(OptionResponse::of)
                                       .toList()
                              )
                              .build();
    }
}
