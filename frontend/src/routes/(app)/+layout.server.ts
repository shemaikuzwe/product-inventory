import { error, redirect } from "@sveltejs/kit";
import { API_BASE } from "#lib/index.ts";
import type { ApiResponse, User } from "#lib/types/index.ts";
import type { LayoutServerLoad } from "./$types";

export const load: LayoutServerLoad = async ({ fetch, request, url }) => {
	const response = await fetch(`${API_BASE}/auth/session`, {
		headers: {
			cookie: request.headers.get("cookie") ?? ""
		}
	});

	if (response.status === 401) {
		redirect(303, `/auth/login?redirect=${encodeURIComponent(url.pathname + url.search)}`);
	}
	if (!response.ok) {
		error(response.status, "Could not load session");
	}

	const { data } = (await response.json()) as ApiResponse<User>;
	return { user: data };
};
