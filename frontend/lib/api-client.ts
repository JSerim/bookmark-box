import axios, { isAxiosError } from 'axios';

// 백엔드 에러 응답 형식 (ErrorResponse) 
type ApiError = {
  code: string;
  message: string;
  errors?: { field: string; message: string }[];
};

function toErrorMessage(error: unknown): string {
  if (isAxiosError<ApiError>(error)) {
    const body = error.response?.data;
    if (body?.errors && body.errors.length > 0) {
      return body.errors.map((e) => `${e.field}: ${e.message}`).join(", ");
    }
    if (body?.message) {
      return body.message;
    }
    if (error.response) {
      return `요청 실패 (${error.response.status})`;
    }
    return "서버에 연결할 수 없습니다.";
  }
  return String(error);
}

export const apiClient = axios.create({
  baseURL: process.env.NEXT_PUBLIC_API_BASE_URL,
});

// 모든 실패 응답을 "화면에 보여줄 문구가 담긴 Error"로 통일
apiClient.interceptors.response.use(
  (response) => response,
  (error: unknown) => Promise.reject(new Error(toErrorMessage(error))),
);