package umonaz.omnibus.client.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import lombok.Builder;

/**
 * 5-1) 요청 데이터(reqData)의 JSON 구성
 * 암호화는 AES128/CBC/PKCS7 패딩 후, Base64 Encoding으로 사용(java jce 이용 시 PKCS5 표기)
 */
@Builder
@JsonPropertyOrder({"requestno", "returnurl", "sitecode"})
public record NiceAuthRequestContext(
        @JsonProperty("requestno") String requestno,
        @JsonProperty("returnurl") String returnurl,
        @JsonProperty("sitecode") String sitecode) {}
