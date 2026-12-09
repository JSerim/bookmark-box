package com.bookmarkbox.backend.bookmark;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;

    public BookmarkService(BookmarkRepository bookmarkRepository) {
        this.bookmarkRepository = bookmarkRepository;
    }

    @Transactional
    public BookmarkResponse create(BookmarkCreateRequest request) {
        Bookmark bookmark = new Bookmark(request.title(), request.url());
        Bookmark saved = bookmarkRepository.save(bookmark);
        return BookmarkResponse.from(saved);
    }

    @Transactional(readOnly = true)
    public List<BookmarkResponse> findAll() {
        return bookmarkRepository.findAll().stream()
                .map(BookmarkResponse::from)
                .toList();
    }
}
