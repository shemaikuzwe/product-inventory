<script lang="ts">
	import { createMutation, useQueryClient } from '@tanstack/svelte-query';
	import { toast } from 'svelte-sonner';
	import * as AlertDialog from '#lib/components/ui/alert-dialog/index.ts';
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

	const remove = createMutation(() => ({
		mutationFn: async () => {
			if (!product) throw new Error('No product selected');

			const response = await fetcher(`/products/${product.id}`, { method: 'DELETE' });

			if (!response.ok) {
				const body = await response.json().catch(() => null);
				throw new Error(body?.data?.message ?? body?.message ?? 'Could not delete product');
			}
		},
		onSuccess: async () => {
			open = false;
			await queryClient.invalidateQueries({ queryKey: ['products'] });
			toast.success('Product deleted');
		},
		onError: (err) => {
			toast.error(err.message);
		}
	}));
</script>

<AlertDialog.Root bind:open>
	<AlertDialog.Content>
		<AlertDialog.Header>
			<AlertDialog.Title>Delete product?</AlertDialog.Title>
			<AlertDialog.Description>
				This will permanently delete {product?.name ?? 'this product'}. This action cannot be undone.
			</AlertDialog.Description>
		</AlertDialog.Header>
		<AlertDialog.Footer>
			<AlertDialog.Cancel>Cancel</AlertDialog.Cancel>
			<AlertDialog.Action variant="destructive" disabled={remove.isPending} onclick={() => remove.mutate()}>
				{remove.isPending ? 'Deleting...' : 'Delete'}
			</AlertDialog.Action>
		</AlertDialog.Footer>
	</AlertDialog.Content>
</AlertDialog.Root>
