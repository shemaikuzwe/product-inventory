import { API_BASE } from "#lib/index.ts";

export function fetcher(url: string, options?: RequestInit) {
	return fetch(`${API_BASE}${url}`, {
		...options,
		credentials: "include",
		headers: {
			"Content-Type": "application/json"
		}
	});
}
