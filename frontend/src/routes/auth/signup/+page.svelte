<script lang="ts">
	import { goto } from '$app/navigation';
	import { createMutation } from '@tanstack/svelte-query';
	import { toast } from 'svelte-sonner';
	import { Button } from '#lib/components/ui/button/index.ts';
	import { Input } from '#lib/components/ui/input/index.ts';
	import { Label } from '#lib/components/ui/label/index.ts';
	import { fetcher } from '#lib/fetcher.ts';

	let name = $state('');
	let email = $state('');
	let password = $state('');
	let error = $state('');

	const signup = createMutation(() => ({
		mutationFn: async () => {
			const response = await fetcher('/auth/signup', {
				method: 'POST',
				body: JSON.stringify({ name: name.trim(), email: email.trim(), password })
			});

			if (!response.ok) {
				const body = await response.json().catch(() => null);
				throw new Error(
					body?.data?.message ?? body?.message ?? body?.detail ?? 'Could not create account'
				);
			}
		},
		onSuccess: async () => {
			toast.success('Account created');
			await goto('/products');
		},
		onError: (err) => {
			error = err.message;
		}
	}));

	function submit(event: SubmitEvent) {
		event.preventDefault();
		error = '';

		if (!name.trim() || !email.trim() || !password) {
			error = 'Name, email and password are required';
			return;
		}

		signup.mutate();
	}
</script>
<svelte:head>
    <title>SignUp</title>
    <meta name="description" content="Get started create your account" />
</svelte:head>

<div class="flex min-h-svh items-center justify-center px-4">
	<div class="w-full max-w-sm">
		<div class="mb-6 text-center">
			<p class="text-sm font-semibold tracking-tight">Store</p>
			<h1 class="mt-2 text-2xl font-semibold tracking-tight">Create an account</h1>
			<p class="mt-1 text-sm text-muted-foreground">Start managing your products in a minute.</p>
		</div>

		<form class="space-y-4 rounded-xl border bg-card p-6" onsubmit={submit}>
			<div class="space-y-2">
				<Label for="name">Name</Label>
				<Input id="name" bind:value={name} placeholder="Your name" required />
			</div>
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
					placeholder="Choose a password"
					required
				/>
			</div>

			{#if error}
				<p class="text-sm text-destructive">{error}</p>
			{/if}

			<Button type="submit" size="lg" class="w-full" disabled={signup.isPending}>
				{signup.isPending ? 'Creating account...' : 'Create account'}
			</Button>
		</form>

		<p class="mt-4 text-center text-sm text-muted-foreground">
			Already have an account?
			<a href="/auth/login" class="font-medium text-foreground underline-offset-4 hover:underline">
				Sign in
			</a>
		</p>
	</div>
</div>
