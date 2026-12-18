"use client";

import { SyntheticEvent, useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { type Bookmark, updateBookmark } from "../lib/bookmarks-api";

type Props = {
  bookmark: Bookmark;
  onDelete: (id: number) => void;
  isDeleting: boolean;
}

export default function BookmarkItem({ bookmark, onDelete, isDeleting }: Props) {
  const queryClient = useQueryClient();
  const [isEditing, setIsEditing] = useState(false);
  const [title, setTitle] = useState(bookmark.title);
  const [url, setUrl] = useState(bookmark.url);

  const updateMutation = useMutation({
    mutationFn: (input: {title: string; url: string}) => updateBookmark(bookmark.id, input),
    onSuccess: () => {
      setIsEditing(false);
      queryClient.invalidateQueries({queryKey: ["bookmarks"]});
    },
  });

  function startEdit() {
    setTitle(bookmark.title);
    setUrl(bookmark.url);
    updateMutation.reset();
    setIsEditing(true);
  }

  function handleSave(e: SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    updateMutation.mutate({title, url});
  }

  if(isEditing) {
    return (
      <li>
        <form onSubmit={handleSave}>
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
          <button type="submit" disabled={updateMutation.isPending}>
            저장
          </button>
          <button type="button" onClick={() => setIsEditing(false)}>
            취소
          </button>
        </form>
        {updateMutation.error && <p>에러: {updateMutation.error.message}</p>}
      </li>
    );
  }

  return (
    <li>
      <a href={bookmark.url}>{bookmark.title}</a>
      <button onClick={startEdit}>
        수정
      </button>
      <button onClick={() => onDelete(bookmark.id)} disabled={isDeleting}>
        삭제
      </button>
    </li>
  );
}