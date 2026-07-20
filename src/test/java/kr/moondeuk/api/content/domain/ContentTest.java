package kr.moondeuk.api.content.domain;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class ContentTest {

    private Content contentWithSize(int fileSize) {
        return new Content("id-1", "owner-1", "note.md", "https://s3/note.md",
                fileSize, Instant.now());
    }

    @Nested
    class 파일_크기_검증 {

        @Test
        void 크기가_1이상_9이하면_유효하다() {
            // given
            Content min = contentWithSize(1);
            Content max = contentWithSize(9);

            // when & then
            assertThat(min.isValid()).isTrue();
            assertThat(max.isValid()).isTrue();
        }

        @Test
        void 크기가_0이하이거나_10이상이면_유효하지_않다() {
            // given
            Content zero = contentWithSize(0);
            Content overLimit = contentWithSize(10);

            // when & then
            assertThat(zero.isValid()).isFalse();
            assertThat(overLimit.isValid()).isFalse();
        }
    }
}
