package com.omnibus.utils.items;

import com.omnibus.domain.items.InteriorItem;
import static com.omnibus.utils.items.RandomUtil.*;
import lombok.Getter;

public class InteriorItemUtil {

    @Getter
    static enum Number{

        NAME(5,"InteriorItem(Name) 난수 설정"),
        CATEGORY(7,"InteriorItem(Category) 난수 설정"),
        IMAGE_URL(19,"InteriorItem(imageUrl) 난수 설정"),
        WIDTH(50, "InteriorItem(width) 난수 설정"),
        HEIGHT(50, "InteriorItem(height) 난수 설정"),
        PRICE(1000, "InteriorItem(price) 난수 설정");

        private final Integer number;
        private final String description;
        
        Number(final Integer number, final String description){
            this.description = description;
            this.number = number;
        }
    }

    public static InteriorItem createDummyInteriorItem(){
        return InteriorItem.builder()
                            .name(createRandomSecureString(Number.NAME.getNumber()))
                            .category(createRandomSecureString(Number.CATEGORY.getNumber()))
                            .imageUrl(createRandomSecureString(Number.IMAGE_URL.getNumber()))
                            .width(createRandomSecureDouble(Number.WIDTH.getNumber()))
                            .height(createRandomSecureDouble(Number.HEIGHT.getNumber()))
                            .price(createRandomSecureInteger(Number.PRICE.getNumber()))
                            .build();       
    }

}
