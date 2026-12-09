package com.bookmarkbox.backend.bookmark;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
    public List<BookmarkResponse> findAll() {
        return bookmarkService.findAll();
    }
}
