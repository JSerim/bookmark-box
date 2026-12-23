package com.bookmarkbox.backend.bookmark;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    Page<Bookmark> findByTitleContainingIgnoreCaseOrUrlContainingIgnoreCase(
            String title, String url, Pageable pageable);
}