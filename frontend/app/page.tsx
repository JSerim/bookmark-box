"use client"

import { SyntheticEvent, useState } from "react";
import {
  keepPreviousData,
  useMutation,
  useQuery,
  useQueryClient,
} from "@tanstack/react-query";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import {
  createBookmark,
  deleteBookmark,
  fetchBookmarks,
} from "@/lib/bookmarks-api";
import BookmarkItem from "./bookmark-item";

const PAGE_SIZE = 5;

export default function Home() {
  const queryClient = useQueryClient();
  const [title, setTitle] = useState("");
  const [url, setUrl] = useState("");
  const [keywordInput, setKeywordInput] = useState(""); // 입력창에 입력 중인 값
  const [keyword, setKeyword] = useState(""); // 실제로 검색에 적용된 값
  const [page, setPage] = useState(0);

  // 조회 - keyword, page 변경 시 자동 재조회
  const bookmarksQuery = useQuery({
    queryKey: ["bookmarks", { keyword, page }],
    queryFn: () => fetchBookmarks({ keyword, page, size: PAGE_SIZE }),
    placeholderData: keepPreviousData,
  });

  // 등록 - 성공 시, 입력창 비우고 첫 페이지로 이동
  const createMutation = useMutation({
    mutationFn: createBookmark,
    onSuccess: () => {
      setTitle("");
      setUrl("");
      setPage(0);
      queryClient.invalidateQueries({ queryKey: ["bookmarks"] });
    },
  });

  // 삭제 - 현재 페이지의 마지막 항목을 삭제한 경우 이전 페이지로 이동
  const deleteMutation = useMutation({
    mutationFn: deleteBookmark,
    onSuccess: () => {
      if (bookmarksQuery.data?.content.length === 1 && page > 0) {
        setPage(page -1);
      }
      queryClient.invalidateQueries({ queryKey: ["bookmarks"] });
    },
  });

  function handleSubmit(e: SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    createMutation.mutate({ title, url });
  }

  function handleSearch(e: SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    setKeyword(keywordInput.trim());
    setPage(0); // 검색 시, 첫 페이지로 이동
  }

  const data = bookmarksQuery.data;
  const totalPages = Math.max(data?.totalPages ?? 1, 1);

  return(
    <main className="mx-auto max-w-2xl space-y-6 p-6">
      <h1 className="text-2xl font-bold">북마크 보관함</h1>

      <Card>
        <CardHeader>
          <CardTitle>북마크 등록</CardTitle>
        </CardHeader>
        <CardContent className="space-y-2">
          <form onSubmit={handleSubmit}>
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
            <Button type="submit" disabled={createMutation.isPending}>
              등록
            </Button>
          </form>
          {createMutation.error && <p className="text-sm text-destructive">에러: {createMutation.error.message}</p>}
        </CardContent>
      </Card>


      <form onSubmit={handleSearch} className="flex gap-2">
        <Input 
          type="text"
          placeholder="제목 또는 URL 검색"
          value={keywordInput}
          onChange={(e) => setKeywordInput(e.target.value)}
        />
        <Button type="submit" variant="secondary">
          검색
        </Button>
      </form>

      {bookmarksQuery.isPending && (<p className="text-sm text-muted-foreground">불러오는 중...</p>)}
      {bookmarksQuery.error && (<p className="text-sm text-destructive">에러: {bookmarksQuery.error.message}</p>)}
      {deleteMutation.error && (<p className="text-sm text-destructive">에러: {deleteMutation.error.message}</p>)}
      {data && data.content.length === 0 && (<p className="text-sm text-muted-foreground">결과가 없습니다.</p>)}

      <ul>
        {data?.content.map((b) => (
          <BookmarkItem 
            key={b.id}
            bookmark={b}
            onDelete={(id) => deleteMutation.mutate(id)}
            isDeleting={deleteMutation.isPending}
          />
        ))}
      </ul>

      <div className="flex items-center justify-center gap-4">
        <Button variant="outline" size="sm" onClick={() => setPage(page - 1)} disabled={page === 0}>
          이전
        </Button>
        <span className="text-sm">
          {page + 1} / {totalPages}
        </span>
        <Button variant="outline" size="sm" onClick={() => setPage(page + 1)} disabled={page + 1 >= totalPages}>
          다음
        </Button>
      </div>
    </main>
  )
}