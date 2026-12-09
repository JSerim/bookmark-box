package com.bookmarkbox.backend.bookmark;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record BookmarkCreateRequest(
    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 200, message = "제목은 200자 이하여야 합니다.")
    String title,

    @NotBlank(message = "URL은 필수입니다.")
    @Size(max = 2000, message = "URL은 2000자 이하여야 합니다.")
    @Pattern(regexp = "^https?://.+", message = "URL은 http:// 또는 https://로 시작해야 합니다.")
    String url
) {
}
