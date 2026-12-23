package com.bookmarkbox.backend.bookmark;

import com.bookmarkbox.backend.common.NotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.bookmarkbox.backend.common.PageResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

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
    public PageResponse<BookmarkResponse> search(String keyword, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 100);
        Pageable pageable = PageRequest.of(
                safePage, safeSize, Sort.by(Sort.Direction.DESC, "createdAt", "id"));

        String trimmed = keyword.trim();
        Page<BookmarkResponse> result = bookmarkRepository
                .findByTitleContainingIgnoreCaseOrUrlContainingIgnoreCase(trimmed, trimmed, pageable)
                .map(BookmarkResponse::from);
        return PageResponse.from(result);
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
