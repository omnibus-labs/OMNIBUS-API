package umonaz.omnibus.decoration.port.out;

import java.util.List;

import umonaz.omnibus.decoration.domain.command.param.VariantParam;
import umonaz.omnibus.decoration.domain.model.Handle;


public interface HandleVariantRelationLoader {

    void apply(List<VariantParam> variantParams, Handle handle);
} 