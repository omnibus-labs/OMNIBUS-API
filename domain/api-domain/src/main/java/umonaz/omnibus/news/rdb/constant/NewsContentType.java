package umonaz.omnibus.news.rdb.constant;

/**
 * 소식 본문을 어디서 그리는지. 앱이 상세 화면을 고르는 기준이다.
 *
 * <p>둘로 나눈 것은 운영이 두 가지를 다 필요로 하기 때문이다. 짧은 공지는 앱이 직접 그리는 편이 빠르고, 이벤트
 * 페이지처럼 이미지와 레이아웃이 있는 것은 웹으로 띄우는 편이 앱 배포를 기다리지 않는다.
 */
public enum NewsContentType {

    /** 앱이 직접 그린다. 본문 텍스트({@code body})를 쓴다. */
    NATIVE,

    /** 앱이 웹뷰로 띄운다. 링크({@code linkUrl})를 쓴다. */
    WEBVIEW
}
