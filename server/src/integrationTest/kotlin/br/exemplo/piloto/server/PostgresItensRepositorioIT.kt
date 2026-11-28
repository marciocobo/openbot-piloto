package br.exemplo.piloto.server

import org.flywaydb.core.Flyway
import org.postgresql.ds.PGSimpleDataSource
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Roda sobre um PostgreSQL vazio (service container do CI), com todas as migrações e dados fictícios. */
class PostgresItensRepositorioIT {
    private val banco = PGSimpleDataSource().apply {
        serverNames = arrayOf(System.getenv("PGHOST") ?: "localhost")
        portNumbers = intArrayOf((System.getenv("PGPORT") ?: "5432").toInt())
        databaseName = System.getenv("PGDATABASE") ?: "piloto"
        user = System.getenv("PGUSER") ?: "piloto"
        password = System.getenv("PGPASSWORD") ?: ""
    }

    @BeforeTest
    fun prepararBanco() {
        val flyway = Flyway.configure().dataSource(banco).cleanDisabled(false).load()
        flyway.clean()
        val resultado = flyway.migrate()
        check(resultado.success) { "Migrações falharam" }
    }

    @Test
    fun listaOQueFoiGravado() {
        banco.connection.use { conexao ->
            conexao.createStatement().use {
                it.executeUpdate("INSERT INTO itens (nome, quantidade) VALUES ('Café', 1), ('Arroz', 2)")
            }
        }
        val itens = ItensServico(PostgresItensRepositorio(banco)).listar()
        assertEquals(listOf("Arroz" to 2, "Café" to 1), itens.map { it.nome to it.quantidade })
        assertEquals(36, itens.first().id.length)
    }

    @Test
    fun bancoRecusaQuantidadeNegativa() {
        val erro = runCatching {
            banco.connection.use { conexao ->
                conexao.createStatement().use { it.executeUpdate("INSERT INTO itens (nome, quantidade) VALUES ('X', -1)") }
            }
        }.exceptionOrNull()
        assertEquals("23514", (erro as java.sql.SQLException).sqlState)
    }
}
