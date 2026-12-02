<script lang="ts">
	import { HugeiconsIcon } from '@hugeicons/svelte';
	import { MoreHorizontalIcon } from '@hugeicons/core-free-icons';
	import * as Table from '#lib/components/ui/table/index.ts';
	import * as DropdownMenu from '#lib/components/ui/dropdown-menu/index.ts';
	import { Badge } from '#lib/components/ui/badge/index.ts';
	import { Button } from '#lib/components/ui/button/index.ts';
	import { Skeleton } from '#lib/components/ui/skeleton/index.ts';
	import { formatDate, formatRwf } from '#lib/index.ts';
	import type { Product } from '#lib/types/index.ts';

	let {
		products,
		loading,
		onEdit,
		onStock,
		onDelete
	}: {
		products: Product[];
		loading: boolean;
		onEdit: (product: Product) => void;
		onStock: (product: Product) => void;
		onDelete: (product: Product) => void;
	} = $props();
</script>

<Table.Root>
	<Table.Header>
		<Table.Row>
			<Table.Head>Product</Table.Head>
			<Table.Head class="text-right">Price</Table.Head>
			<Table.Head>Stock</Table.Head>
			<Table.Head class="hidden md:table-cell">Updated</Table.Head>
			<Table.Head class="w-10">
				<span class="sr-only">Actions</span>
			</Table.Head>
		</Table.Row>
	</Table.Header>

	<Table.Body>
		{#if loading}
			{#each Array(5) as _, index (index)}
				<Table.Row>
					<Table.Cell><Skeleton class="h-4 w-40" /></Table.Cell>
					<Table.Cell class="text-right"><Skeleton class="ml-auto h-4 w-20" /></Table.Cell>
					<Table.Cell><Skeleton class="h-5 w-24" /></Table.Cell>
					<Table.Cell class="hidden md:table-cell"><Skeleton class="h-4 w-28" /></Table.Cell>
					<Table.Cell><Skeleton class="ml-auto size-7" /></Table.Cell>
				</Table.Row>
			{/each}
		{:else}
			{#each products as product (product.id)}
				<Table.Row>
					<Table.Cell class="font-medium">{product.name}</Table.Cell>
					<Table.Cell class="text-right tabular-nums">{formatRwf(product.price)}</Table.Cell>
					<Table.Cell>
						{#if product.qtyInStock === 0}
							<Badge variant="destructive">Out of stock</Badge>
						{:else if product.qtyInStock <= 5}
							<Badge variant="outline">Low · {product.qtyInStock}</Badge>
						{:else}
							<Badge variant="secondary">{product.qtyInStock} in stock</Badge>
						{/if}
					</Table.Cell>
					<Table.Cell class="hidden text-muted-foreground md:table-cell">
						{formatDate(product.updatedAt)}
					</Table.Cell>
					<Table.Cell class="text-right">
						<DropdownMenu.Root>
							<DropdownMenu.Trigger>
								{#snippet child({ props })}
									<Button {...props} variant="ghost" size="icon-sm" aria-label="Product actions">
										<HugeiconsIcon icon={MoreHorizontalIcon} strokeWidth={2} />
									</Button>
								{/snippet}
							</DropdownMenu.Trigger>
							<DropdownMenu.Content align="end">
								<DropdownMenu.Item onSelect={() => onEdit(product)}>Edit</DropdownMenu.Item>
								<DropdownMenu.Item onSelect={() => onStock(product)}>Change stock</DropdownMenu.Item>
								<DropdownMenu.Separator />
								<DropdownMenu.Item variant="destructive" onSelect={() => onDelete(product)}>
									Delete
								</DropdownMenu.Item>
							</DropdownMenu.Content>
						</DropdownMenu.Root>
					</Table.Cell>
				</Table.Row>
			{/each}
		{/if}
	</Table.Body>
</Table.Root>
