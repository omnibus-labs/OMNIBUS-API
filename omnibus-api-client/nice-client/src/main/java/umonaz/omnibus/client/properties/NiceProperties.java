package umonaz.omnibus.client.properties;

import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.UUID;
import org.springframework.boot.context.properties.ConfigurationProperties;
import umonaz.omnibus.client.request.NiceAuthRequest;
import umonaz.omnibus.client.request.NiceAuthRequestContext;
import umonaz.omnibus.client.request.data.NiceAuthRequestBody;
import umonaz.omnibus.client.request.data.NiceAuthRequestHeader;
import umonaz.omnibus.client.request.payload.NiceAuthRequestPayload;
import umonaz.omnibus.client.response.NiceAuthResponseBody;

@ConfigurationProperties(prefix = "omnibus.nice")
public record NiceProperties(
    String clientId,
    String permanentToken,
    String requestUrl,
    String productId,
    String redirectUrl,
    String requestNo
) {
    
    public NiceProperties{
        requestNo = UUID.randomUUID().toString().substring(0,30);
    }

    public NiceAuthRequestContext getRequestContext( final NiceAuthResponseBody niceAuthResponseBody ){
      return NiceAuthRequestContext.builder()
                                   .requestno( requestNo )
                                   .returnurl( redirectUrl )
                                   .sitecode( niceAuthResponseBody.siteCode() )
                                   .build();
    }

    public NiceAuthRequest generateNiceAuthRequest(){
        Date now = Date.from( Instant.now() );

        long currentMillisecond = now.getTime() / 1000;
        final String message = permanentToken.concat(":").concat(Long.toString(currentMillisecond)).concat(":").concat(clientId);
        final String token = Base64.getEncoder().encodeToString(message.getBytes(StandardCharsets.UTF_8));

        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMddHHmmss");
        String reqDtim = dateFormat.format(now); 
        String encMode = "1";

        return NiceAuthRequest.builder()
                              .header(new HashMap<String, String>(){
                                {
                                    put("Authorization", "Bearer ".concat(token));
                                    put("ProductID", productId);
                                }
                                })
                              .body(
                                NiceAuthRequestPayload.builder()
                                               .dataHeader(
                                                 NiceAuthRequestHeader.builder()
                                                           .cntyCD("ko")
                                                           .build())
                                               .dataBody(
                                                 NiceAuthRequestBody.builder()
                                                         .reqDtim(reqDtim)
                                                         .reqNo(requestNo)
                                                         .encMode(encMode)
                                                         .build())
                                               .build())
                              .build();
    }

} 
