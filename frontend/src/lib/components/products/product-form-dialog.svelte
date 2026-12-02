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

	let name = $state('');
	let price = $state<number | undefined>(undefined);
	let qtyInStock = $state<number | undefined>(0);
	let error = $state('');

	$effect(() => {
		if (!open) return;

		name = product?.name ?? '';
		price = product?.price;
		qtyInStock = product?.qtyInStock ?? 0;
		error = '';
	});

	const save = createMutation(() => ({
		mutationFn: async () => {
			const response = await fetcher(product ? `/products/${product.id}` : '/products', {
				method: product ? 'PUT' : 'POST',
				body: JSON.stringify({
					name: name.trim(),
					price: Number(price),
					qtyInStock: Number(qtyInStock)
				})
			});

			if (!response.ok) {
				const body = await response.json().catch(() => null);
				throw new Error(body?.data?.message ?? body?.message ?? 'Could not save product');
			}
		},
		onSuccess: async () => {
			await queryClient.invalidateQueries({ queryKey: ['products'] });
			toast.success(product ? 'Product updated' : 'Product created');
			open = false;
		},
		onError: (err) => {
			error = err.message;
		}
	}));

	function submit(event: SubmitEvent) {
		event.preventDefault();
		error = '';

		if (!name.trim()) {
			error = 'Name is required';
			return;
		}
		if (!Number.isFinite(Number(price)) || Number(price) < 0) {
			error = 'Enter a valid price';
			return;
		}
		if (!Number.isInteger(Number(qtyInStock)) || Number(qtyInStock) < 0) {
			error = 'Enter a valid stock quantity';
			return;
		}

		save.mutate();
	}
</script>

<Dialog.Root bind:open>
	<Dialog.Content>
		<Dialog.Header>
			<Dialog.Title>{product ? 'Edit product' : 'New product'}</Dialog.Title>
			<Dialog.Description>
				{product ? 'Update the product details.' : 'Add a product to your catalog.'}
			</Dialog.Description>
		</Dialog.Header>

		<form class="space-y-4" onsubmit={submit}>
			<div class="space-y-2">
				<Label for="product-name">Name</Label>
				<Input id="product-name" bind:value={name} placeholder="e.g. Wireless mouse" required />
			</div>

			<div class="grid grid-cols-2 gap-3">
				<div class="space-y-2">
					<Label for="product-price">Price (RWF)</Label>
					<Input id="product-price" type="number" min="0" step="1" bind:value={price} required />
				</div>
				<div class="space-y-2">
					<Label for="product-qty">Stock</Label>
					<Input id="product-qty" type="number" min="0" step="1" bind:value={qtyInStock} required />
				</div>
			</div>

			{#if error}
				<p class="text-sm text-destructive">{error}</p>
			{/if}

			<Dialog.Footer>
				<Button type="button" variant="outline" onclick={() => (open = false)}>Cancel</Button>
				<Button type="submit" disabled={save.isPending}>
					{save.isPending ? 'Saving...' : product ? 'Save changes' : 'Create product'}
				</Button>
			</Dialog.Footer>
		</form>
	</Dialog.Content>
</Dialog.Root>
