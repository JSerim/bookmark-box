import { apiClient } from "./api-client";

const BASE_PATH = "/api/bookmarks";

export type Bookmark = {
  id: number;
  title: string;
  url: string;
  createdAt: string;
};

export type PageResponse<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
}

export async function fetchBookmarks(params: {
  keyword: string;
  page: number;
  size: number;
}): Promise<PageResponse<Bookmark>> {
  const res = await apiClient.get<PageResponse<Bookmark>>(BASE_PATH, { params }); 
  return res.data;
}

export async function createBookmark(input: {
  title: string;
  url: string;
}): Promise<void> {
  await apiClient.post(BASE_PATH, input);
}

export async function updateBookmark(
  id: number,
  input: { 
    title: string; 
    url: string;
  },
): Promise<Bookmark> {
  const res = await apiClient.put<Bookmark>(`${BASE_PATH}/${id}`, input); 
  return res.data;
}

export async function deleteBookmark(id: number): Promise<void> {
  await apiClient.delete(`${BASE_PATH}/${id}`);
}