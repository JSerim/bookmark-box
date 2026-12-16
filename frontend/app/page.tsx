"use client";

import { useEffect, useState } from "react";

type Bookmark = {
  id: number;
  title: string;
  url: string;
  createdAt: string;
};

export default function Home() {
  const [bookmark, setBookmarks] = useState<Bookmark[]>([]);
  const [error, setError] = useState<string |null>(null);

  useEffect(() => {
    fetch("http://localhost:8080/api/bookmarks")
      .then((res) => res.json())
      .then((data) => setBookmarks(data))
      .catch((e) => setError(String(e)));
  }, []);

  return(
    <main>
      <h1>북마크 보관함</h1>
      {error && <p>에러: {error}</p>}
      <ul>
        {bookmark.map((b) => (
          <li key={b.id}>
            <a href={b.url}>{b.title}</a>
          </li>
        ))}
      </ul>
    </main>
  );
}