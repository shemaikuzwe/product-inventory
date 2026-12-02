<script lang="ts">
	import { goto } from '$app/navigation';
	import { page } from '$app/state';
	import { createMutation } from '@tanstack/svelte-query';
	import { Button } from '#lib/components/ui/button/index.ts';
	import { Input } from '#lib/components/ui/input/index.ts';
	import { Label } from '#lib/components/ui/label/index.ts';
	import { fetcher } from '#lib/fetcher.ts';

	let email = $state('');
	let password = $state('');
	let error = $state('');

	const login = createMutation(() => ({
		mutationFn: async () => {
			const response = await fetcher('/auth/login', {
				method: 'POST',
				body: JSON.stringify({ email: email.trim(), password })
			});

			if (!response.ok) {
				const body = await response.json().catch(() => null);
				throw new Error(
					body?.data?.message ?? body?.message ?? body?.detail ?? 'Invalid email or password'
				);
			}
		},
		onSuccess: async () => {
			const target = page.url.searchParams.get('redirect');
			await goto(target?.startsWith('/') && !target.startsWith('//') ? target : '/products');
		},
		onError: (err) => {
			error = err.message;
		}
	}));

	function submit(event: SubmitEvent) {
		event.preventDefault();
		error = '';

		if (!email.trim() || !password) {
			error = 'Email and password are required';
			return;
		}

		login.mutate();
	}
</script>
<svelte:head>
    <title>Login</title>
    <meta name="description" content="Login to access your account" />
</svelte:head>
<div class="flex min-h-svh items-center justify-center px-4">
	<div class="w-full max-w-sm">
		<div class="mb-6 text-center">
			<p class="text-sm font-semibold tracking-tight">Store</p>
			<h1 class="mt-2 text-2xl font-semibold tracking-tight">Welcome back</h1>
			<p class="mt-1 text-sm text-muted-foreground">Sign in to manage your products.</p>
		</div>

		<form class="space-y-4 rounded-xl border bg-card p-6" onsubmit={submit}>
			<div class="space-y-2">
				<Label for="email">Email</Label>
				<Input id="email" type="email" bind:value={email} placeholder="you@example.com" required />
			</div>
			<div class="space-y-2">
				<Label for="password">Password</Label>
				<Input
					id="password"
					type="password"
					bind:value={password}
					placeholder="Enter your password"
					required
				/>
			</div>

			{#if error}
				<p class="text-sm text-destructive">{error}</p>
			{/if}

			<Button type="submit" size="lg" class="w-full" disabled={login.isPending}>
				{login.isPending ? 'Signing in...' : 'Sign in'}
			</Button>
		</form>

		<p class="mt-4 text-center text-sm text-muted-foreground">
			Don't have an account?
			<a href="/auth/signup" class="font-medium text-foreground underline-offset-4 hover:underline">
				Sign up
			</a>
		</p>
	</div>
</div>
