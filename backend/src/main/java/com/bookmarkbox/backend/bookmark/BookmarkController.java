package com.bookmarkbox.backend.bookmark;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.bookmarkbox.backend.common.PageResponse;

import java.awt.print.Book;
import java.util.List;

@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookmarkResponse create(@Valid @RequestBody BookmarkCreateRequest request) {
        return bookmarkService.create(request);
    }

    @GetMapping
    public PageResponse<BookmarkResponse> search(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
        ) {
        return bookmarkService.search(keyword, page, size);
    }

    @GetMapping("/{id}")
    public BookmarkResponse findById(@PathVariable Long id) { // 1번 방식
        return bookmarkService.findById(id);
    }

    @PutMapping("/{id}")
    public BookmarkResponse update(@PathVariable Long id, @Valid @RequestBody BookmarkUpdateRequest request) {
        return bookmarkService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable("id") Long bookmarkId) { // 2번 방식
        bookmarkService.delete(bookmarkId);
    }
}
