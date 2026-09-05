package umonaz.omnibus.interior.rdb.entity.variant;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import umonaz.omnibus.basic.rdb.BasicTime;
import umonaz.omnibus.interior.rdb.entity.Prop;

@Entity
@Table(schema = "omnibus", name = "interior_variant")
@BatchSize(size = 10)
@AllArgsConstructor(access = AccessLevel.PUBLIC)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
@Setter(AccessLevel.PUBLIC)
@Getter
public class InteriorVariant extends BasicTime {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "interior_variant_id")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, mappedBy = "variant")
    private Prop prop;

    @Column(name = "variant_type")
    private String type;

    @Column(name = "variant_default_option_name")
    private String defaultOptionName;

    /** 앱이 배열 위치(colorIndex)로 색을 고르므로 순서를 데이터베이스에서 못 박는다. */
    @Builder.Default
    @OneToMany(mappedBy = "variant", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sortOrder ASC")
    @BatchSize(size = 10)
    private List<Option> options = new ArrayList<Option>();

    /**
     * 팔레트의 다음 빈 자리.
     *
     * <p>색을 새로 등록하면 기존 색 뒤에 붙는다. 개수가 아니라 최댓값 다음을 쓰는 것은 중간의 색을 지운 팔레트에서도
     * 자리가 겹치지 않게 하기 위해서다. 자리가 겹치면 둘 사이의 순서가 보장되지 않아, 앱이 팔레트 위치로 고르는 색이
     * 조회할 때마다 달라진다.
     */
    public int nextPaletteSlot() {
        return options.stream()
                        .map(Option::getSortOrder)
                        .filter(Objects::nonNull)
                        .mapToInt(Integer::intValue)
                        .max()
                        .orElse(-1)
                + 1;
    }
}
