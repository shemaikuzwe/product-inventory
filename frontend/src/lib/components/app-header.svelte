<script lang="ts">
	import { goto } from '$app/navigation';
	import { toast } from 'svelte-sonner';
	import { HugeiconsIcon } from '@hugeicons/svelte';
	import { ArrowDown01Icon } from '@hugeicons/core-free-icons';
	import * as DropdownMenu from '#lib/components/ui/dropdown-menu/index.ts';
	import { Avatar, AvatarFallback } from '#lib/components/ui/avatar/index.ts';
	import { fetcher } from '#lib/fetcher.ts';
	import type { User } from '#lib/types/index.ts';

	let { user }: { user: User } = $props();
	let loggingOut = $state(false);

	const initials = $derived(
		user.name
			.split(' ')
			.filter(Boolean)
			.slice(0, 2)
			.map((part) => part[0])
			.join('')
			.toUpperCase()
	);

	async function logout() {
		loggingOut = true;
		const response = await fetcher('/auth/logout');

		if (!response.ok) {
			toast.error('Could not log out');
			loggingOut = false;
			return;
		}

		await goto('/auth/login');
	}
</script>

<header class="border-b">
	<div class="mx-auto flex h-14 w-full max-w-5xl items-center justify-between gap-4 px-4">
		<div class="flex items-center gap-5">
			<a href="/products" class="text-sm font-semibold tracking-tight">Store</a>
			<a
				href="/products"
				class="text-sm text-muted-foreground transition-colors hover:text-foreground"
			>
				Products
			</a>
		</div>

		<DropdownMenu.Root>
			<DropdownMenu.Trigger>
				{#snippet child({ props })}
					<button
						{...props}
						class="flex items-center gap-2 rounded-full p-1 pr-2 transition-colors hover:bg-muted"
					>
						<Avatar class="size-7">
							<AvatarFallback class="text-xs">{initials}</AvatarFallback>
						</Avatar>
						<span class="hidden max-w-40 truncate text-sm sm:block">{user.name}</span>
						<HugeiconsIcon icon={ArrowDown01Icon} strokeWidth={2} class="hidden size-3.5 sm:block" />
					</button>
				{/snippet}
			</DropdownMenu.Trigger>

			<DropdownMenu.Content align="end" class="w-56">
				<DropdownMenu.Label class="px-2 py-1.5">
					<span class="block text-sm font-medium">{user.name}</span>
					<span class="block truncate text-xs font-normal text-muted-foreground">{user.email}</span>
				</DropdownMenu.Label>
				<DropdownMenu.Separator />
				<DropdownMenu.Item disabled={loggingOut} onSelect={logout}>
					{loggingOut ? 'Logging out...' : 'Log out'}
				</DropdownMenu.Item>
			</DropdownMenu.Content>
		</DropdownMenu.Root>
	</div>
</header>
