"use client";

import { SyntheticEvent, useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { type Bookmark, updateBookmark } from "@/lib/bookmarks-api";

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
      <li className="rounded-md border p-3">
        <form onSubmit={handleSave} className="flex gap-2">
          <Input
            type="text"
            placeholder="제목"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
          />
          <Input
            type="text"
            placeholder="https://..."
            value={url}
            onChange={(e) => setUrl(e.target.value)}
          />
          <Button type="submit" size="sm" disabled={updateMutation.isPending}>
            저장
          </Button>
          <Button type="button" variant="outline" size="sm" onClick={() => setIsEditing(false)}>
            취소
          </Button>
        </form>
        {updateMutation.error && (<p className="mt-2 text-sm text-destructive">에러: {updateMutation.error.message}</p>)}
      </li>
    );
  }

  return (
    <li className="flex items-center justify-between gap-2 rounded-md border p-3">
      <div className="min-w-0">
        <a href={bookmark.url} className="block truncate font-medium hover:underline">{bookmark.title}</a>
        <p className="truncate text-sm text-muted-foreground">{bookmark.url}</p>
      </div>
      <div className="flex shrink-0 gap-2">
        <Button variant="outline" size="sm" onClick={startEdit}>
          수정
        </Button>
        <Button variant="outline" size="sm" onClick={() => onDelete(bookmark.id)} disabled={isDeleting}>
          삭제
        </Button>
      </div>
    </li>
  );
}