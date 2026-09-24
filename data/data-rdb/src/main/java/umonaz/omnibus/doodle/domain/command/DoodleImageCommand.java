package umonaz.omnibus.doodle.domain.command;

import java.util.UUID;
import lombok.Builder;
import umonaz.omnibus.file.UploadFile;

/**
 * 문 하나의 낙서를 이 PNG 로 바꾼다는 명령.
 *
 * <p>이번에 그린 선만 담지 않는다. 클라이언트가 기존 낙서 PNG 를 배경으로 깔고 그 위에 선과 지우개를
 * 얹어 합성한 결과 한 장이 올라온다. 서버가 합성하지 않는 것은 지우개 때문이다. 픽셀을 지우는 동작은
 * 스트로크로 표현할 수 없어, 나누어 받으면 무엇을 얼마나 지웠는지를 서버가 다시 그려 봐야 한다.
 *
 * @param doorId 낙서가 붙을 문. 피드는 남의 문, MY DOOR 는 로그인 사용자 본인의 문이다.
 * @param uploaderId 올린 사용자. 사용 용량이 이 사용자 앞으로 잡히고, 나중에 회수할 때 주인 판정에 쓰인다.
 * @param image 합성이 끝난 PNG 한 장
 */
@Builder
public record DoodleImageCommand(UUID doorId, UUID uploaderId, UploadFile image) {}
