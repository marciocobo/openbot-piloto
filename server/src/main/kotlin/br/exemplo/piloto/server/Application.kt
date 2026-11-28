package br.exemplo.piloto.server

import io.ktor.server.engine.embeddedServer
import io.ktor.server.netty.Netty
import org.flywaydb.core.Flyway
import org.postgresql.ds.PGSimpleDataSource

/** Ponto de entrada: lê a configuração do ambiente, aplica as migrações e sobe a API. */
fun main() {
    val banco = PGSimpleDataSource().apply {
        serverNames = arrayOf(System.getenv("PGHOST") ?: "localhost")
        portNumbers = intArrayOf((System.getenv("PGPORT") ?: "5432").toInt())
        databaseName = System.getenv("PGDATABASE") ?: "piloto"
        user = System.getenv("PGUSER") ?: "piloto"
        password = System.getenv("PGPASSWORD") ?: ""
    }
    Flyway.configure().dataSource(banco).load().migrate()
    embeddedServer(Netty, port = (System.getenv("PORT") ?: "8080").toInt()) {
        modulo(ItensServico(PostgresItensRepositorio(banco)))
    }.start(wait = true)
}
