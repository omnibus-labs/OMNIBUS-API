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

    /** 팔레트에 찍는 색. 앱은 이 값으로 색상칩을 그리고, 없을 때만 이미지를 크롭한다. */
    private final String swatchColor;

    private final Boolean isPaid;

    private final Integer price;

    public static OptionResponse of(final Option option) {
        return OptionResponse.builder()
                .name(option.getName())
                .imageUrl(option.getImage().getFullURI())
                .swatchColor(option.getSwatchColor())
                .isPaid(option.getIsPaid())
                .price(option.getPrice())
                .build();
    }
}
