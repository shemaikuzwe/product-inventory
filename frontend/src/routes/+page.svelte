<script lang="ts">
  import { fetcher } from '#lib/fetcher.ts';
    import type { PaginationResponse, Product } from '#lib/types/index.ts';
  import { createQuery } from '@tanstack/svelte-query'

  const query = createQuery<PaginationResponse<Product>>(() => ({
    queryKey: ['products'],
    queryFn: () => {
      return fetcher("/products");
    }
  }))
</script>

<div>
  {#if query.isPending}
  <p>Loading ...</p>
  {:else if query.isError}
  <p>Error: {query.error.message}</p>
  {:else if query.isSuccess}
  <!-- {#each  query.data as product }
      <p>{}</p>
  {/each} -->
  {/if}
  </div>
