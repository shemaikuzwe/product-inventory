<script lang="ts">
	import { browser } from '$app/env';
	import { createQuery, keepPreviousData } from '@tanstack/svelte-query';
	import { HugeiconsIcon } from '@hugeicons/svelte';
	import { Add01Icon, PackageIcon, Search01Icon } from '@hugeicons/core-free-icons';
	import { Button } from '#lib/components/ui/button/index.ts';
	import { Input } from '#lib/components/ui/input/index.ts';
	import * as Empty from '#lib/components/ui/empty/index.ts';
	import * as Pagination from '#lib/components/ui/pagination/index.ts';
	import ProductTable from '#lib/components/products/product-table.svelte';
	import ProductFormDialog from '#lib/components/products/product-form-dialog.svelte';
	import StockDialog from '#lib/components/products/stock-dialog.svelte';
	import DeleteProductDialog from '#lib/components/products/delete-product-dialog.svelte';
	import { fetcher } from '#lib/fetcher.ts';
	import type { Pagination as PaginationResult, PaginationResponse, Product } from '#lib/types/index.ts';

	let page = $state(1);
	let search = $state('');
	let debouncedSearch = $state('');

	let formOpen = $state(false);
	let editing = $state<Product | null>(null);
	let stockOpen = $state(false);
	let stockProduct = $state<Product | null>(null);
	let deleteOpen = $state(false);
	let deleting = $state<Product | null>(null);

	$effect(() => {
		const term = search;
		const timeout = setTimeout(() => {
			debouncedSearch = term;
			page = 1;
		}, 300);

		return () => clearTimeout(timeout);
	});

	const productsQuery = createQuery(() => ({
		queryKey: ['products', page, debouncedSearch],
		queryFn: async (): Promise<PaginationResult<Product>> => {
			const params = new URLSearchParams({ page: String(page), size: '10' });
			const term = debouncedSearch.trim();
			if (term) params.set('search', term);

			const response = await fetcher(`/products?${params.toString()}`);
			if (!response.ok) throw new Error('Could not load products');

			const { data } = (await response.json()) as PaginationResponse<Product>;
			return data;
		},
		enabled: browser,
		placeholderData: keepPreviousData
	}));

	// if the current page falls out of range (e.g. after deleting the last item), step back
	$effect(() => {
		const meta = productsQuery.data?.meta;
		if (!meta || productsQuery.isFetching || page <= meta.totalPages) return;

		page = Math.max(meta.totalPages, 1);
	});

	function openCreate() {
		editing = null;
		formOpen = true;
	}

	function openEdit(product: Product) {
		editing = product;
		formOpen = true;
	}

	function openStock(product: Product) {
		stockProduct = product;
		stockOpen = true;
	}

	function openDelete(product: Product) {
		deleting = product;
		deleteOpen = true;
	}
</script>

<div class="mb-6 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
	<div>
		<h1 class="text-2xl font-semibold tracking-tight">Products</h1>
		<p class="mt-1 text-sm text-muted-foreground">Manage your catalog and stock.</p>
	</div>
	<Button onclick={openCreate}>
		<HugeiconsIcon icon={Add01Icon} strokeWidth={2} data-icon="inline-start" />
		New product
	</Button>
</div>

<div class="mb-3">
	<div class="relative w-full sm:max-w-xs">
		<HugeiconsIcon
			icon={Search01Icon}
			strokeWidth={2}
			class="pointer-events-none absolute top-1/2 left-2.5 size-4 -translate-y-1/2 text-muted-foreground"
		/>
		<Input bind:value={search} placeholder="Search products..." class="pl-8" aria-label="Search products" />
	</div>
</div>

{#if productsQuery.isError && !productsQuery.data}
	<div class="flex flex-col items-center gap-3 rounded-xl border bg-card px-6 py-12 text-center">
		<p class="text-sm text-muted-foreground">Could not load products.</p>
		<Button variant="outline" size="sm" onclick={() => productsQuery.refetch()}>Try again</Button>
	</div>
{:else if !productsQuery.isPending && (productsQuery.data?.data.length ?? 0) === 0}
	<Empty.Root class="border bg-card py-12">
		<Empty.Header>
			<Empty.Media variant="icon">
				<HugeiconsIcon icon={PackageIcon} strokeWidth={2} />
			</Empty.Media>
			<Empty.Title>{search.trim() ? 'No products found' : 'No products yet'}</Empty.Title>
			<Empty.Description>
				{search.trim()
					? 'Try a different search term.'
					: 'Create your first product to start managing your catalog.'}
			</Empty.Description>
		</Empty.Header>
		{#if !search.trim()}
			<Empty.Content>
				<Button onclick={openCreate}>
					<HugeiconsIcon icon={Add01Icon} strokeWidth={2} data-icon="inline-start" />
					New product
				</Button>
			</Empty.Content>
		{/if}
	</Empty.Root>
{:else}
	{@const meta = productsQuery.data?.meta}
	<div
		class="overflow-hidden rounded-xl border bg-card {productsQuery.isPlaceholderData ? 'opacity-60' : ''}"
	>
		<ProductTable
			products={productsQuery.data?.data ?? []}
			loading={productsQuery.isPending}
			onEdit={openEdit}
			onStock={openStock}
			onDelete={openDelete}
		/>
	</div>

	{#if meta}
		<div class="mt-3 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
			<p class="text-sm text-muted-foreground">
				{meta.total}
				{meta.total === 1 ? 'product' : 'products'}
			</p>

			{#if meta.totalPages > 1}
				<Pagination.Root count={meta.total} perPage={meta.size} bind:page class="mx-0 w-auto">
					{#snippet children({ pages, currentPage })}
						<Pagination.Content>
							<Pagination.Item>
								<Pagination.Previous />
							</Pagination.Item>
							{#each pages as item (item.key)}
								{#if item.type === 'ellipsis'}
									<Pagination.Item>
										<Pagination.Ellipsis />
									</Pagination.Item>
								{:else}
									<Pagination.Item>
										<Pagination.Link page={item} isActive={currentPage === item.value} />
									</Pagination.Item>
								{/if}
							{/each}
							<Pagination.Item>
								<Pagination.Next />
							</Pagination.Item>
						</Pagination.Content>
					{/snippet}
				</Pagination.Root>
			{/if}
		</div>
	{/if}
{/if}

<ProductFormDialog bind:open={formOpen} product={editing} />
<StockDialog bind:open={stockOpen} product={stockProduct} />
<DeleteProductDialog bind:open={deleteOpen} product={deleting} />
