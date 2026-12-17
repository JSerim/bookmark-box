"use client";

import { SyntheticEvent, useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  createBookmark,
  deleteBookmark,
  fetchBookmarks,
} from "../lib/bookmarks-api";

export default function Home() {
  const queryClient = useQueryClient();
  const [title, setTitle] = useState("");
  const [url, setUrl] = useState("");

  const bookmarksQuery = useQuery({
    queryKey: ["bookmarks"],
    queryFn: fetchBookmarks,
  });

  const createMutation = useMutation({
    mutationFn: createBookmark,
    onSuccess: () => {
      setTitle("");
      setUrl("");
      queryClient.invalidateQueries({ queryKey: ["bookmarks"] });
    },
  });

  const deleteMutation = useMutation({
    mutationFn: deleteBookmark,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["bookmarks"] });
    },
  });

  function handleSubmit(e: SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    createMutation.mutate({ title, url });
  }

  return (
    <main>
      <h1>북마크 보관함</h1>

      <form onSubmit={handleSubmit}>
        <input
          type="text"
          placeholder="제목"
          value={title}
          onChange={(e) => setTitle(e.target.value)}
        />
        <input
          type="text"
          placeholder="https://..."
          value={url}
          onChange={(e) => setUrl(e.target.value)}
        />
        <button type="submit" disabled={createMutation.isPending}>
          등록
        </button>
      </form>
      {createMutation.error && <p>에러: {createMutation.error.message}</p>}

      {bookmarksQuery.isPending && <p>불러오는 중...</p>}
      {bookmarksQuery.error && <p>에러: {bookmarksQuery.error.message}</p>}
      {deleteMutation.error && <p>에러: {deleteMutation.error.message}</p>}

      <ul>
        {bookmarksQuery.data?.map((b) => (
          <li key={b.id}>
            <a href={b.url}>{b.title}</a>
            <button
              onClick={() => deleteMutation.mutate(b.id)}
              disabled={deleteMutation.isPending}
            >
              삭제
            </button>
          </li>
        ))}
      </ul>
    </main>
  );
}