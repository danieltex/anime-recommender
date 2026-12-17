package io.github.danieltex.animerecommender.catalog

import io.micronaut.data.jdbc.annotation.JdbcRepository
import io.micronaut.data.model.Page
import io.micronaut.data.model.Pageable
import io.micronaut.data.model.query.builder.sql.Dialect
import io.micronaut.data.repository.CrudRepository

@JdbcRepository(dialect = Dialect.POSTGRES)
interface AnimeRepository : CrudRepository<Anime, Long> {
    fun findBySourceKey(sourceKey: String): Anime?
    fun findByTitleIlike(title: String, pageable: Pageable): Page<Anime>
}
