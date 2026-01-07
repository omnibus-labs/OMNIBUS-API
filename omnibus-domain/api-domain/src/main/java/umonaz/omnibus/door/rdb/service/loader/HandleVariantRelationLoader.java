package umonaz.omnibus.door.rdb.service.loader;

import java.util.List;

import umonaz.omnibus.door.rdb.entity.decoration.Handle;
import umonaz.omnibus.door.rdb.service.command.param.VariantParam;


public interface HandleVariantRelationLoader {

    void apply(List<VariantParam> variantParams, Handle handle);
} 