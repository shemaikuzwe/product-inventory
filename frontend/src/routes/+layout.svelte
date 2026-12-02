<script lang="ts">
	import './layout.css';
	import favicon from '#lib/assets/favicon.svg';
	import type { LayoutProps } from './$types';
	import { QueryClient, QueryClientProvider } from '@tanstack/svelte-query';
	import { Toaster } from '#lib/components/ui/sonner/index.ts';
	import { ModeWatcher } from 'mode-watcher';

	let { children }: LayoutProps = $props();
	const client = new QueryClient();
</script>

<svelte:head>
    <title>Products</title>
    <meta name="description" content="manage your products with ease"/>
	<link rel="icon" href={favicon} />
</svelte:head>

<ModeWatcher defaultMode="system" disableTransitions={true} />

<QueryClientProvider {client}>
	{@render children()}
</QueryClientProvider>

<Toaster />
