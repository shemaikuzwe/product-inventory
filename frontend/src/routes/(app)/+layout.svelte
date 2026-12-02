<script lang="ts">
	import AppHeader from '#lib/components/app-header.svelte';
	import type { LayoutProps } from './$types';

	let { data, children }: LayoutProps = $props();
</script>

<div class="min-h-svh bg-background">
	<AppHeader user={data.user} />
	<main class="mx-auto w-full max-w-5xl px-4 py-6">
		{@render children()}
	</main>
</div>
