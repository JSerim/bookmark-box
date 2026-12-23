const API_URL = `${process.env.NEXT_PUBLIC_API_BASE_URL}/api/bookmarks`;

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

type ApiError = {
  code: string;
  message: string;
  errors?: { field: string; message: string }[];
};

async function toErrorMessage(res: Response): Promise<string> {
  try {
    const body: ApiError = await res.json();
    if (body.errors && body.errors.length > 0) {
      return body.errors.map((e) => `${e.field}: ${e.message}`).join(", ");
    }
    return body.message;
  } catch {
    return `요청 실패 (${res.status})`;
  }
}

async function request(url: string, init?: RequestInit): Promise<Response> {
  const res = await fetch(url, init);
  if (!res.ok) {
    throw new Error(await toErrorMessage(res));
  }
  return res;
}

export async function fetchBookmarks(params: {
  keyword: string;
  page: number;
  size: number;
}): Promise<PageResponse<Bookmark>> {
  const query = new URLSearchParams({
    keyword: params.keyword,
    page: String(params.page),
    size: String(params.size),
  });
  const res = await request(`${API_URL}?${query}`);
  return res.json();
}

export async function createBookmark(input: {
  title: string;
  url: string;
}): Promise<void> {
  await request(API_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
}

export async function updateBookmark(
  id: number,
  input: { 
    title: string; 
    url: string;
  },
): Promise<Bookmark> {
  const res = await request(`${API_URL}/${id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(input),
    });
  return res.json();
}

export async function deleteBookmark(id: number): Promise<void> {
  await request(`${API_URL}/${id}`, { method: "DELETE" });
}