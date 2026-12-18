package umonaz.omnibus.serializer;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.io.IOException;
import java.util.Objects;
import java.util.Optional;

public class OptionalToEmptyListSerializer extends JsonSerializer<Optional<?>> {

    @Override
    public void serialize(Optional<?> value, JsonGenerator gen, SerializerProvider serializers) throws IOException {
        if (Objects.isNull(value) || value.isEmpty()) {
            gen.writeStartArray();
            gen.writeEndArray();
        } else {
            serializers.defaultSerializeValue(value.get(), gen);
        }
    }
}
