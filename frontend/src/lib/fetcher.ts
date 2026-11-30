export async function fetcher(url: string, options?: RequestInit) {
  const baseUrl = import.meta.env.API_BASE_URL ?? "http://localhost:8080";
  const response = await fetch(`${baseUrl}${url}`, {
    ...options,
    credentials: "include",
    headers: {
      "Content-Type": "application/json"
    }
  });
  if (!response.ok) {
    const error = await response.json().catch(() => null);
    throw new Error(error?.message ||"something went wrong");
  }
  return response;
}
