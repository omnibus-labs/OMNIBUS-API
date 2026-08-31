package umonaz.omnibus.event;

import lombok.Builder;
import umonaz.omnibus.event.common.Event;

/**
 * 회수된 자산의 스토리지 객체를 지우라는 신호.
 *
 * <p>업로드({@link CreateImageEvent})와 같이 커밋 뒤에 처리한다. 롤백된 트랜잭션이 남의 파일을 지우면 되돌릴 방법이 없다.
 *
 * @param fileName 스토리지 객체 키. {@code asset.file_name} 이 그대로 키다.
 */
@Builder
public record DeleteImageEvent(String fileName) implements Event {}
