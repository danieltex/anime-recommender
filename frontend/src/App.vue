<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import { searchAnime, type Anime } from './api/anime'

const query = ref('')
const animes = ref<Anime[]>([])
const total = ref(0)
const error = ref('')
const broken = ref(new Set<number>()) // images that failed to load (offline)

let timer: ReturnType<typeof setTimeout> | undefined
async function load() {
  try {
    const page = await searchAnime(query.value)
    animes.value = page.content
    total.value = page.totalSize
    error.value = ''
  } catch (e) {
    error.value = (e as Error).message
  }
}

watch(query, () => {
  clearTimeout(timer)
  timer = setTimeout(load, 250)
})
onMounted(load)
</script>

<template>
  <main>
    <h1>Anime Recommender</h1>
    <input v-model="query" type="search" placeholder="Search the catalog…" />
    <p v-if="error" class="error">{{ error }}</p>
    <p v-else class="count">{{ total }} anime</p>

    <ul class="grid">
      <li v-for="a in animes" :key="a.id" class="card">
        <img
          v-if="a.thumbnail && !broken.has(a.id)"
          :src="a.thumbnail"
          :alt="a.title"
          @error="broken.add(a.id)"
        />
        <div v-else class="placeholder">{{ a.title.charAt(0) }}</div>
        <h2>{{ a.title }}</h2>
        <p>
          {{ a.type }} · {{ a.episodes }} ep<template v-if="a.seasonYear"> · {{ a.seasonYear }}</template>
          <template v-if="a.score"> · ★ {{ a.score }}</template>
        </p>
      </li>
    </ul>
  </main>
</template>

<style scoped>
main { max-width: 1100px; margin: 0 auto; padding: 24px; text-align: left; }
input { width: 100%; padding: 10px 12px; font-size: 1rem; box-sizing: border-box; }
.grid { list-style: none; padding: 0; display: grid; gap: 16px; grid-template-columns: repeat(auto-fill, minmax(150px, 1fr)); }
.card img, .placeholder { width: 100%; aspect-ratio: 2 / 3; object-fit: cover; border-radius: 6px; }
.placeholder { display: grid; place-items: center; font-size: 3rem; background: #8884; }
.card h2 { font-size: 0.95rem; margin: 8px 0 2px; }
.card p { font-size: 0.8rem; margin: 0; opacity: 0.7; }
.error { color: #c33; }
</style>
