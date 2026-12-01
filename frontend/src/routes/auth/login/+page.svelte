<script lang="ts">
    import Button from "#lib/components/ui/button/button.svelte";
    import Input from "#lib/components/ui/input/input.svelte";
    import { fetcher } from "#lib/fetcher.ts";
    import { goto } from "$app/navigation";
    import { createMutation } from "@tanstack/svelte-query";


    let email=$state("");
    let password=$state("");
    let error=$state("");
    const loginMutation=createMutation(()=>({
      mutationFn:async ()=>{
        const res=await fetcher("/auth/login",{
          method:"POST",
          body:JSON.stringify({
            email:"",
            password:""
          })
        });
        if(!res.ok){
          throw new Error((await res.json())?.message);
        }
        goto("/")
      },
      onError:(err)=>{
        error=err?.message || "failed to login";
      }
    }));

</script>


<div class="flex mt-20 justify-center items-center">
    {#if error}
        <span class="text-destructive text-lg">{error}</span>
        {/if}
    <form class="w-100 rounded-md border p-5 space-y-5" onsubmit={(e)=>{
      e.preventDefault();
      loginMutation.mutate()}}>
        <Input name="email" placeholder="Enter email"  bind:value={email}/>
        <Input name="password" type="password" bind:value={password} placeholder="Enter password" />
        <Button>
            {#if loginMutation.isPending}
            Signing in ....
            {:else }
            Login
            {/if}
        </Button>
        <!-- <a href="h">Don't have account??</a> -->
    </form>
</div>
