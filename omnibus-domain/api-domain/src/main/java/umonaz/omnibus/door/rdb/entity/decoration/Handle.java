package umonaz.omnibus.door.rdb.entity.decoration;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;
import umonaz.omnibus.door.rdb.core.vo.decoration.Position;
import umonaz.omnibus.door.rdb.entity.variant.HandleVariant;

@Entity
@DiscriminatorValue(value = "handle")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder(toBuilder = true)
@Setter(AccessLevel.PUBLIC)
@BatchSize(size = 10)
@Getter
public class Handle extends DoorDecoration{


    @Embedded
    @AttributeOverrides(
        {
            @AttributeOverride(name = "dx", column = @Column(name = "handle_dx")),
            @AttributeOverride(name = "dy", column = @Column(name = "handle_dy"))
        }
    )
    private Position position;

    @OneToMany(mappedBy = "handle", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 10)
    @Builder.Default
    private List<HandleVariant> variants = new ArrayList<HandleVariant>();

    @Builder.Default
    @Column(name = "size", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Double> size = new HashMap<String,Double>();
    
    @Builder.Default
    @Column(name = "ui_properties", columnDefinition = "json")
    @JdbcTypeCode(SqlTypes.JSON)
    private Map<String, Double> uiProperties = new HashMap<String,Double>();

}
