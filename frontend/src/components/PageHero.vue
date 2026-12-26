<script setup lang="ts">
defineProps<{
  title: string
  subtitle?: string
}>()
</script>

<template>
  <section class="page-hero">
    <h1 class="page-hero-title">{{ title }}</h1>
    <p v-if="subtitle" class="page-hero-sub">{{ subtitle }}</p>
  </section>
</template>
