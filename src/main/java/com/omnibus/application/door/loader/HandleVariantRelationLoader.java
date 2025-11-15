package com.omnibus.application.door.loader;

import java.util.List;

import com.omnibus.domain.door.decoration.Handle;
import com.omnibus.presentation.rest.door.decoration.dto.request.nested.VariantRequest;

public interface HandleVariantRelationLoader {

    void apply(List<VariantRequest> variantRequests, Handle handle);
} 