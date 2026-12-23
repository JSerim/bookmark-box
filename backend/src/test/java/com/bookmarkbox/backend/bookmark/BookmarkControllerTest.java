package com.bookmarkbox.backend.bookmark;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.bookmarkbox.backend.common.NotFoundException;

import java.util.List;

import static org.mockito.BDDMockito.willThrow;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import com.bookmarkbox.backend.common.PageResponse;

@WebMvcTest(BookmarkController.class)
class BookmarkControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BookmarkService bookmarkService;

    @Test
    @DisplayName("북마크 등록에 성공하면 201과 저장된 북마크를 돌려준다")
    void createSuccess() throws Exception {
        BookmarkResponse response = new BookmarkResponse(
                1L, "Spring", "https://spring.io", LocalDateTime.now());
        given(bookmarkService.create(any())).willReturn(response);

        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Spring\",\"url\":\"https://spring.io\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Spring"));
    }

    @Test
    @DisplayName("제목이 비어 있으면 400과 VALIDATION_ERROR를 돌려준다")
    void createFailsWhenTitleIsBlank() throws Exception {
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"url\":\"https://spring.io\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    private BookmarkResponse sampleResponse() {
        return new BookmarkResponse(1L, "Spring", "https://spring.io", LocalDateTime.now());
    }

    @Test
    @DisplayName("URL이 http(s)로 시작하지 않으면 400과 url 필드 에러를 돌려준다")
    void createFailsWhenUrlIsInvalid() throws Exception {
        mockMvc.perform(post("/api/bookmarks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Spring\",\"url\":\"javascript:alert(1)\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("url"));
    }

    @Test
    @DisplayName("목록 조회에 성공하면 200과 페이지 응답을 돌려준다")
    void searchSuccess() throws Exception {
        PageResponse<BookmarkResponse> page =
                new PageResponse<>(List.of(sampleResponse()), 0, 10, 1, 1);
        given(bookmarkService.search("spring", 0, 10)).willReturn(page);

        mockMvc.perform(get("/api/bookmarks").param("keyword", "spring"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @DisplayName("page가 숫자가 아니면 400과 INVALID_PARAMETER를 돌려준다")
    void searchWithInvalidPage() throws Exception {
        mockMvc.perform(get("/api/bookmarks").param("page", "abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.errors[0].field").value("page"));
    }

    @Test
    @DisplayName("단건 조회에 성공하면 200과 북마크를 돌려준다")
    void findByIdSuccess() throws Exception {
        given(bookmarkService.findById(1L)).willReturn(sampleResponse());

        mockMvc.perform(get("/api/bookmarks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("없는 id를 조회하면 404와 NOT_FOUND를 돌려준다")
    void findByIdNotFound() throws Exception {
        given(bookmarkService.findById(99L)).willThrow(new NotFoundException("없음"));

        mockMvc.perform(get("/api/bookmarks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("삭제에 성공하면 204를 돌려준다")
    void deleteSuccess() throws Exception {
        mockMvc.perform(delete("/api/bookmarks/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("없는 id를 삭제하면 404와 NOT_FOUND를 돌려준다")
    void deleteNotFound() throws Exception {
        willThrow(new NotFoundException("없음")).given(bookmarkService).delete(99L);

        mockMvc.perform(delete("/api/bookmarks/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }

    @Test
    @DisplayName("id가 숫자가 아니면 400과 INVALID_PARAMETER를 돌려준다")
    void findByIdWithInvalidId() throws Exception {
        mockMvc.perform(get("/api/bookmarks/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_PARAMETER"))
                .andExpect(jsonPath("$.errors[0].field").value("id"));
    }

    @Test
    @DisplayName("수정에 성공하면 200과 수정된 북마크를 돌려준다")
    void updateSuccess() throws Exception {
        BookmarkResponse response = new BookmarkResponse(
                1L, "수정됨", "https://spring.io/projects", LocalDateTime.now());
        given(bookmarkService.update(eq(1L), any())).willReturn(response);

        mockMvc.perform(put("/api/bookmarks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"수정됨\",\"url\":\"https://spring.io/projects\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("수정됨"));
    }

    @Test
    @DisplayName("수정 시 제목이 비어 있으면 400과 VALIDATION_ERROR를 돌려준다")
    void updateFailsWhenTitleIsBlank() throws Exception {
        mockMvc.perform(put("/api/bookmarks/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"\",\"url\":\"https://spring.io\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    @Test
    @DisplayName("없는 id를 수정하면 404와 NOT_FOUND를 돌려준다")
    void updateNotFound() throws Exception {
        given(bookmarkService.update(eq(99L), any())).willThrow(new NotFoundException("없음"));

        mockMvc.perform(put("/api/bookmarks/99")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"수정됨\",\"url\":\"https://spring.io\"}"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
    }
}