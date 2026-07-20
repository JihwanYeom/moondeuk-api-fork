package kr.moondeuk.api.content.application;

import kr.moondeuk.api.content.domain.repository.ContentRepository;

// TODO: ContentRepository 구현체가 생기면 @Service로 빈 등록
public class ContentService {
    private final ContentRepository contentRepository;

    public ContentService(ContentRepository contentRepository) {
        this.contentRepository = contentRepository;
    }
}
