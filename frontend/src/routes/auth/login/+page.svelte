<script lang="ts">
    import Button from "#lib/components/ui/button/button.svelte";
    import Input from "#lib/components/ui/input/input.svelte";
</script>


<div class="flex mt-20 justify-center items-center">
    <div class="w-100 rounded-md border p-5 space-y-5 ">
        <Input name="email" placeholder="Enter email" />
        <Input name="password" placeholder="Enter password" />
        <Button>Login</Button>
        <!-- <a href="h">Don't have account??</a> -->
    </div>
</div>
