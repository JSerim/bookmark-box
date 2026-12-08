package com.bookmarkbox.backend.bookmark;

import java.time.LocalDateTime;

public record BookmarkResponse(Long id, String title, String url, LocalDateTime createdAt) {

    public static BookmarkResponse from(Bookmark bookmark) {
        return new BookmarkResponse(
                bookmark.getId(),
                bookmark.getTitle(),
                bookmark.getUrl(),
                bookmark.getCreatedAt()
        );
    }
}
