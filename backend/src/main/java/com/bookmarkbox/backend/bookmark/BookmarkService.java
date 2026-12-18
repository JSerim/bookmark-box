package com.bookmarkbox.backend.bookmark;

import com.bookmarkbox.backend.common.NotFoundException;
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

    @Transactional(readOnly = true)
    public BookmarkResponse findById(Long id) {
        Bookmark bookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("북마크를 찾을 수 없습니다. id=" + id));
        return BookmarkResponse.from(bookmark);
    }

    @Transactional
    public void delete(Long id) {
        if (!bookmarkRepository.existsById(id)) {
            throw new NotFoundException("북마크를 찾을 수 없습니다. id=" + id);
        }
        bookmarkRepository.deleteById(id);
    }

    @Transactional
    public BookmarkResponse update(Long id, BookmarkUpdateRequest request) {
        Bookmark bookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("북마크를 찾을 수 없습니다. id=" + id));
        bookmark.update(request.title(), request.url());
        return BookmarkResponse.from(bookmark);
    }
}
