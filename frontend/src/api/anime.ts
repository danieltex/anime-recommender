export interface Anime {
  id: number
  title: string
  type: string
  status: string
  episodes: number
  season: string | null
  seasonYear: number | null
  score: number | null
  picture: string | null
  thumbnail: string | null
  studios: string[]
  tags: string[]
}

export interface Page<T> {
  content: T[]
  totalSize: number
  totalPages: number
  pageNumber: number
}

export async function searchAnime(q: string, page = 0, size = 24): Promise<Page<Anime>> {
  const params = new URLSearchParams({ q, page: String(page), size: String(size), sort: 'title' })
  const res = await fetch(`/api/anime?${params}`)
  if (!res.ok) throw new Error(`Catalog request failed (${res.status})`)
  return res.json()
}
