package br.exemplo.piloto.server

import javax.sql.DataSource

class PostgresItensRepositorio(private val banco: DataSource) : ItensRepositorio {
    override fun listar(): List<ItemDto> = banco.connection.use { conexao ->
        conexao.prepareStatement("SELECT id, nome, quantidade FROM itens").use { consulta ->
            consulta.executeQuery().use { linhas ->
                buildList {
                    while (linhas.next()) {
                        add(ItemDto(linhas.getString("id"), linhas.getString("nome"), linhas.getInt("quantidade")))
                    }
                }
            }
        }
    }
}
