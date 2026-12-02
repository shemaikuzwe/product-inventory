<script lang="ts">
	import { createMutation, useQueryClient } from '@tanstack/svelte-query';
	import { toast } from 'svelte-sonner';
	import * as Dialog from '#lib/components/ui/dialog/index.ts';
	import { Button } from '#lib/components/ui/button/index.ts';
	import { Input } from '#lib/components/ui/input/index.ts';
	import { Label } from '#lib/components/ui/label/index.ts';
	import { fetcher } from '#lib/fetcher.ts';
	import type { Product } from '#lib/types/index.ts';

	let {
		open = $bindable(false),
		product = null
	}: {
		open: boolean;
		product: Product | null;
	} = $props();

	const queryClient = useQueryClient();

	let quantity = $state<number | undefined>(0);
	let error = $state('');

	$effect(() => {
		if (!open) return;

		quantity = product?.qtyInStock ?? 0;
		error = '';
	});

	const save = createMutation(() => ({
		mutationFn: async () => {
			if (!product) throw new Error('No product selected');

			const response = await fetcher('/products/stock', {
				method: 'PATCH',
				body: JSON.stringify({
					prodId: product.id,
					quantity: Number(quantity)
				})
			});

			if (!response.ok) {
				const body = await response.json().catch(() => null);
				throw new Error(body?.data?.message ?? body?.message ?? 'Could not update stock');
			}
		},
		onSuccess: async () => {
			await queryClient.invalidateQueries({ queryKey: ['products'] });
			toast.success('Stock updated');
			open = false;
		},
		onError: (err) => {
			error = err.message;
		}
	}));

	function submit(event: SubmitEvent) {
		event.preventDefault();
		error = '';

		if (!Number.isInteger(Number(quantity)) || Number(quantity) < 0) {
			error = 'Enter a valid stock quantity';
			return;
		}

		save.mutate();
	}
</script>

<Dialog.Root bind:open>
	<Dialog.Content>
		<Dialog.Header>
			<Dialog.Title>Change stock</Dialog.Title>
			<Dialog.Description>
				Set the available quantity for {product?.name ?? 'this product'}.
			</Dialog.Description>
		</Dialog.Header>

		<form class="space-y-4" onsubmit={submit}>
			<div class="space-y-2">
				<Label for="stock-quantity">Quantity</Label>
				<Input id="stock-quantity" type="number" min="0" step="1" bind:value={quantity} required />
			</div>

			{#if error}
				<p class="text-sm text-destructive">{error}</p>
			{/if}

			<Dialog.Footer>
				<Button type="button" variant="outline" onclick={() => (open = false)}>Cancel</Button>
				<Button type="submit" disabled={save.isPending}>
					{save.isPending ? 'Saving...' : 'Update stock'}
				</Button>
			</Dialog.Footer>
		</form>
	</Dialog.Content>
</Dialog.Root>
