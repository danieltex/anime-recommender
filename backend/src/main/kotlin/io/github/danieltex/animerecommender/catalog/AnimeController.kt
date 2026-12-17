package io.github.danieltex.animerecommender.catalog

import io.micronaut.data.model.Page
import io.micronaut.data.model.Pageable
import io.micronaut.http.HttpResponse
import io.micronaut.http.annotation.Controller
import io.micronaut.http.annotation.Get
import io.micronaut.http.annotation.QueryValue
import io.micronaut.security.annotation.Secured
import io.micronaut.security.rules.SecurityRule

@Secured(SecurityRule.IS_ANONYMOUS)
@Controller("/api/anime")
class AnimeController(private val repository: AnimeRepository) {

    @Get
    fun search(@QueryValue(defaultValue = "") q: String, pageable: Pageable): Page<Anime> =
        repository.findByTitleIlike("%${q.trim()}%", pageable)

    @Get("/{id}")
    fun get(id: Long): HttpResponse<Anime> =
        repository.findById(id).map { HttpResponse.ok(it) }.orElseGet { HttpResponse.notFound() }
}
