package umonaz.omnibus.client.fcm;

import java.util.Map;

public record FcmMessage(String title, String body, Map<String, String> data) {

    public FcmMessage {
        data = Map.copyOf(data);
    }
}
