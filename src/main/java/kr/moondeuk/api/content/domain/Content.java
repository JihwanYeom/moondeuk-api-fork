package kr.moondeuk.api.content.domain;

import lombok.Getter;

import java.time.Instant;

@Getter
public class Content {

    String id;
    String ownerId;
    String name;
    String url;
    FileType fileType;
    int fileSize;
    Instant createdAt;

    public Content(String id, String ownerId, String name, String url, int fileSize, Instant createdAt) {
        this.id = id;
        this.ownerId = ownerId;
        this.name = name;
        this.url = url;
        this.fileSize = fileSize;
        this.createdAt = createdAt;
    }

    public boolean isValid() {
        throw new UnsupportedOperationException("not implemented yet");
    }

}
