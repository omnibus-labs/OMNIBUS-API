package umonaz.omnibus.api.interior.response.nested;

import lombok.Builder;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import umonaz.omnibus.interior.rdb.entity.variant.Option;

@Getter
@RequiredArgsConstructor
@Builder
public final class OptionResponse {

    private final String name;

    private final String imageUrl;

    private final Boolean isPaid;

    private final Integer price;

    public static OptionResponse of(final Option option){
        return OptionResponse.builder()
                             .name(option.getName())
                             .imageUrl(option.getImage().getFullURI())
                             .isPaid(option.getIsPaid())
                             .price(option.getPrice())
                             .build();
    }
}
