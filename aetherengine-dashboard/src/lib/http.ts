const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL as string | undefined) ?? "http://localhost:8080";

export function apiUrl(path: string): string {
  return `${API_BASE_URL}${path}`;
}

export async function fetchJson<T>(input: RequestInfo | URL, init?: RequestInit): Promise<T> {
  const response = await fetch(input, {
    headers: {
      "Content-Type": "application/json",
      ...(init?.headers ?? {})
    },
    ...init
  });

  if (!response.ok) {
    throw new Error(`HTTP ${response.status}: ${response.statusText}`);
  }

  if (response.status === 204) {
    return undefined as T;
  }

  return response.json() as Promise<T>;
}

export async function postJson<TResponse>(path: string, body: unknown): Promise<TResponse> {
  return fetchJson<TResponse>(apiUrl(path), {
    method: "POST",
    body: JSON.stringify(body)
  });
}
