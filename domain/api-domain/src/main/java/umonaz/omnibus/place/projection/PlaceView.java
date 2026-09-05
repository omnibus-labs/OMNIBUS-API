package umonaz.omnibus.place.projection;

/**
 * 빈소 위치 한 곳.
 *
 * <p>부고 작성에서 빈소를 고를 때 쓰는 검색 결과다. 필드 구성은 앱이 이미 쓰고 있던 네이버 Geocoding 응답의 {@code Place} 모델을 그대로
 * 따른다. 서버로 옮기면서 앱 모델까지 바꾸면 화면 코드가 함께 흔들려, 바뀐 것이 「누가 부르는가」 하나로 좁혀지지 않는다.
 *
 * <p>{@code roadAddress} 를 뺀 대부분이 {@code null} 일 수 있다. 「역삼동」처럼 지번 단위로만 있는 곳에는 도로명이 없고, 장소 이름으로
 * 찾은 곳에는 행정구역이 쪼개져 오지 않는다. 화면은 비어 있을 수 있다는 전제로 그린다.
 *
 * <p>좌표를 문자열로 둔다. 카카오가 문자열로 주고 앱도 문자열로 받는다. 중간에서 {@code double} 로 바꾸면 소수점 아래가 반올림돼, 지도에 찍히는
 * 자리가 카카오가 알려 준 자리와 미세하게 달라진다.
 *
 * @param roadAddress 전체 도로명 주소
 * @param jibunAddress 전체 지번 주소
 * @param buildingName 건물명
 * @param dongmyun 동/면
 * @param roadName 도로명
 * @param buildingNumber 건물 번호. 부번이 있으면 {@code 123-4} 처럼 붙여 준다
 * @param sido 시/도
 * @param sigungu 시/군/구
 * @param x 경도
 * @param y 위도
 */
public record PlaceView(
        String roadAddress,
        String jibunAddress,
        String buildingName,
        String dongmyun,
        String roadName,
        String buildingNumber,
        String sido,
        String sigungu,
        String x,
        String y) {}
