# Tela: Itens (itens)

Objetivo: mostrar a lista de itens e, no topo, quantos itens existem e a soma das quantidades.

Entrada: abertura do app ou da página inicial | Saídas: nenhuma

Os tokens estão em [`tokens.md`](tokens.md). As medidas valem em dp (Android), pt (iOS) e px CSS (Web). Os espaços verticais são medidos entre as caixas de linha dos textos, não entre os desenhos das letras.

## Layout (de cima para baixo)

A tela tem fundo `cor-fundo` e margem `esp-16`.

| # | Elemento | Tipo | Conteúdo | Estilo (token) | Tamanho e espaçamento | Comportamento |
|---|---|---|---|---|---|---|
| 1 | Título | Texto | "Itens" | `texto-titulo`, `cor-texto-principal` | Alinhado à esquerda, a 16 da borda. Espaço abaixo: `esp-4` com total; `esp-16` sem total | Aparece nos quatro estados. Não interativo |
| 2 | Total (novo) | Texto | Ver "Texto do total". No exemplo: "3 itens · 6 unidades" | `texto-total`, `cor-texto-secundario` (#616161 sobre #FFFFFF) | Entre o título e a lista, alinhado à esquerda com o título. Altura de linha 20. Espaço `esp-4` acima e `esp-16` abaixo | Só no estado principal. Não interativo |
| 3 | Lista | Lista | Itens em ordem alfabética | — | Largura total; `esp-8` entre linhas | Só no estado principal. Rola quando não cabe na tela (ver Plataformas) |
| 3a | Nome do item | Texto | Nome do item (exemplo: "Arroz") | `texto-corpo`, `cor-texto-principal` | À esquerda, centrado na vertical em linha de `altura-linha-item` | Não interativo |
| 3b | Quantidade do item | Texto | "{quantidade} un." (exemplo: "2 un.") | `texto-corpo`, `cor-texto-secundario` | À direita, na mesma linha do nome | Não interativo |

### Texto do total

Formato:

```text
{N} item|itens · {U} unidade|unidades
```

A barra vertical separa as duas formas possíveis e não aparece na tela.

- `N` é o número de itens da lista carregada. `U` é a soma das quantidades desses itens.
- O separador é o ponto médio "·" (U+00B7), com um espaço comum de cada lado.
- Cada parte decide o singular sozinha: só o número 1 usa "item" ou "unidade".
- Os outros números, inclusive zero, usam "itens" ou "unidades".
- Os números não têm separador de milhar: "1200", nunca "1.200".
- O total é calculado com a lista já carregada. A API não muda.

| N | U | Texto visível | Rótulo de leitura |
|---|---|---|---|
| 3 | 6 | "3 itens · 6 unidades" | "3 itens, 6 unidades" |
| 1 | 2 | "1 item · 2 unidades" | "1 item, 2 unidades" |
| 2 | 1 | "2 itens · 1 unidade" | "2 itens, 1 unidade" |
| 1 | 0 | "1 item · 0 unidades" | "1 item, 0 unidades" |
| 2 | 1200 | "2 itens · 1200 unidades" | "2 itens, 1200 unidades" |

Uma lista sem itens (`N` igual a 0) é o estado vazio: o total não aparece.

Com a fonte do sistema ou o zoom ampliados, o total pode quebrar em mais de uma linha. Ele não é cortado, não ganha reticências e não tem altura fixa; o conteúdo abaixo desce.

## Estados

O total só existe no estado principal. Nos outros três não há texto, elemento vazio nem espaço reservado para ele: o espaço abaixo do título é `esp-16`, como antes desta mudança. Na Web, nos estados vazio e erro, esse `esp-16` se funde com a margem superior `esp-160` da mensagem (colapso de margens do CSS): a distância do título à mensagem é 160, e não 176.

### Principal

- Aparecem: título "Itens", total e lista.
- Com os dados de exemplo: total "3 itens · 6 unidades" e as linhas "Arroz" com "2 un.", "Café" com "1 un." e "Feijão" com "3 un.".
- Do título ao total: `esp-4`. Do total à primeira linha da lista: `esp-16`.
- Ação disponível: rolar, quando a lista não cabe na tela.

### Vazio

- Aparecem: título "Itens" e a mensagem "Nenhum item." em `texto-corpo`, `cor-texto-secundario`, centralizada na horizontal.
- Somem: total e lista.
- Posição da mensagem: no Android e no iOS, centralizada na vertical na área abaixo do título e do `esp-16`; na Web, a 160 (`esp-160`) abaixo do título.
- Ação disponível: nenhuma.

### Carregando

- Aparecem: título "Itens" e três blocos `cor-esqueleto`, com largura total, `altura-linha-item`, `raio-8` e `esp-8` entre eles. O primeiro começa `esp-16` abaixo do título.
- Somem: total e lista. O total de uma carga anterior não permanece na tela.
- Ação disponível: nenhuma.

### Erro

- Aparecem: título "Itens", a mensagem "Não foi possível carregar os itens." em `texto-corpo`, `cor-texto-principal`, e `esp-16` abaixo dela o botão.
- Texto do botão: "Tentar de novo" no Android e no iOS; "Tentar novamente" na Web.
- Botão: fundo `cor-primaria`, texto `cor-sobre-primaria` em `texto-botao`, `altura-botao`, `raio-24`, margem lateral interna `esp-24`. Centralizado na horizontal.
- Botão na Web: sem borda. Largura mínima de 48 px e altura mínima de 48 px (`altura-botao`); com fonte ou zoom ampliados, o botão pode crescer. Na captura de referência, mede 176 × 48 px.
- Foco na Web: quando o botão recebe o foco pelo teclado (`:focus-visible`), aparece um contorno sólido de 2 px em `cor-primaria` (#6750A4), com 2 px de afastamento do botão.
- Somem: total e lista.
- Posição do bloco (mensagem e botão): no Android e no iOS, centralizado na vertical na área abaixo do título e do `esp-16`; na Web, a mensagem fica a 160 (`esp-160`) abaixo do título.
- Ação disponível: o botão volta ao estado carregando e busca a lista outra vez. Se der certo e houver itens, o total aparece com os dados novos.

## Acessibilidade

| Elemento | Rótulo de leitura | Observação |
|---|---|---|
| Título | "Itens" | Primeiro na ordem de leitura |
| Total | "3 itens, 6 unidades" (segue os dados; ver "Texto do total") | Segundo na ordem. Um único elemento de texto, lido com vírgula no lugar do "·". Não interativo, sem foco de teclado e sem anúncio automático |
| Linha da lista | Nome e quantidade visíveis (exemplo: "Arroz", "2 un.") | Depois do total. Não interativa. Sem mudança |
| Mensagem de vazio | "Nenhum item." | Depois do título. Sem mudança |
| Blocos do carregando | Web: "Carregando itens". Android e iOS: sem rótulo | Sem mudança. Ver "Fora de escopo" |
| Mensagem de erro | "Não foi possível carregar os itens." | Depois do título. Sem mudança |
| Botão "Tentar de novo" (Android e iOS) | "Tentar carregar os itens de novo" | Depois da mensagem de erro. Único elemento interativo da tela |
| Botão "Tentar novamente" (Web) | "Tentar carregar os itens novamente" (`aria-label`) | Depois da mensagem de erro. Único elemento interativo da tela. Foco de teclado visível (ver "Erro") |

- Ordem de leitura no estado principal: título, total, lista.
- Ordem de foco de teclado: o título, o total e a lista não entram. No estado de erro, o botão é o único foco.
- "Sem foco de teclado" não esconde o total do leitor de tela: a pessoa chega a ele na leitura em sequência, entre o título e a lista.
- "Sem anúncio automático": o total não é uma região viva. Ele não é anunciado sozinho quando aparece ou quando muda.
- Área de toque: no Android e no iOS, o botão tem 48 de altura, o que atende 48 dp (Android) e 44 pt (iOS). Na Web, o alvo mede pelo menos 48 × 48 px, acima do mínimo de 44 px. O total não tem área de toque.
- Foco na Web: o contorno #6750A4 sobre o fundo #FFFFFF tem contraste de 6,44:1 (mínimo 3:1 para elemento que não é texto). O contorno, o rótulo e o tamanho mínimo são verificados por teste no navegador (`web/testes-e2e/itens.spec.ts`); a captura de referência não mostra o botão com foco.
- Contraste do total: #616161 sobre #FFFFFF é 6,19:1 (mínimo 4,5:1).
- Textos visíveis e rótulos de leitura dos casos de "Texto do total" são verificados por teste de unidade. Eles não aparecem todos nas capturas.

## Plataformas

| Assunto | Android e iOS | Web |
|---|---|---|
| Implementação do rótulo do total | No texto visível, `clearAndSetSemantics` com `contentDescription` igual ao rótulo de leitura | Texto visível com `aria-hidden="true"`; rótulo em um texto oculto só visualmente. Não usar `aria-label` no parágrafo. O texto oculto não ocupa espaço no layout e não usa `display: none` nem `visibility: hidden` |
| Rolagem | Título e total ficam parados no topo; só a lista rola | A página inteira rola; título e total rolam junto com a lista |
| Largura | Largura da tela | Conteúdo centralizado, com `largura-maxima-web` |
| Posição das mensagens de vazio e erro | Centralizada na vertical na área de conteúdo | A 160 (`esp-160`) abaixo do título |
| Texto do botão de erro | "Tentar de novo" | "Tentar novamente" |
| Rótulo de leitura do botão de erro | "Tentar carregar os itens de novo" | "Tentar carregar os itens novamente" |
| Tamanho do botão de erro | 48 de altura (`altura-botao`) | Pelo menos 48 × 48 px |
| Foco de teclado no botão de erro | Sem contorno próprio especificado | Contorno de 2 px em #6750A4, com 2 px de afastamento, em `:focus-visible` |
| Fontes e cores já existentes | Ver `texto-botao` e `cor-texto-principal` em `tokens.md` | Ver `texto-botao` e `cor-texto-principal` em `tokens.md` |

## Fora de escopo

- Filtros, busca e mudanças na API.
- No Compose (Android e iOS), os blocos do estado carregando não têm rótulo de leitura de tela. Essa falta já existe, não deve ser corrigida nesta mudança e fica para uma issue separada.
- Implementar o tema escuro.

## Checklist do QA

Cada item vale para as capturas das três plataformas: Android, iOS e Web, salvo quando o item cita só uma. Compare cada plataforma só com a própria referência; não compare imagens entre plataformas.

Capturas de referência: Android e iOS têm 1170 × 2532 px, com 3 px por dp ou pt. A Web tem 390 × 664 px, com 1 px por px CSS. Medidas na imagem têm tolerância de 1 dp, pt ou px CSS.

"Referência anterior" é a captura da `main` antes da linha do total. No estado de erro da Web, ela já mostra o botão "Tentar novamente" da issue #8.

1. Principal: o título "Itens" está na mesma posição, tamanho e cor da referência anterior.
2. Principal: há uma linha com o texto exato "3 itens · 6 unidades" entre o título e o item "Arroz".
3. Principal: o ponto "·" aparece entre "3 itens" e "6 unidades", com um espaço de cada lado.
4. Principal: o total está alinhado à esquerda com o título e com os nomes dos itens, na margem de 16. Entre os desenhos das primeiras letras, é aceita diferença de até 3, por causa da folga lateral de cada letra.
5. Principal: o total está em uma única linha, sem corte e sem reticências.
6. Principal: o total é menor que os nomes dos itens (14 contra 16) e tem peso regular (400), sem negrito.
7. Principal: o total é cinza #616161, a mesma cor das quantidades "2 un.", "1 un." e "3 un.", sobre fundo #FFFFFF.
8. Principal: o total não tem fundo, borda, ícone, sublinhado nem aparência de botão ou link.
9. Principal: os nomes e as quantidades das três linhas estão 24 abaixo da posição da referência anterior (72 px nas imagens de Android e iOS; 24 px na da Web). Isso corresponde a 4 acima do total, 20 de altura de linha e 16 abaixo dele, no lugar dos 16 anteriores entre título e lista.
10. Principal: as linhas continuam em ordem "Arroz", "Café", "Feijão", com a mesma distância entre si, o mesmo alinhamento, os mesmos textos, tamanhos e cores da referência anterior.
11. Vazio: não há total; título e "Nenhum item." estão iguais à referência anterior, nas mesmas posições.
12. Carregando: não há total nem espaço reservado; título e três blocos estão iguais à referência anterior. O primeiro bloco começa na mesma posição (y = 204 px em Android e iOS; y = 65 px na Web).
13. Erro: não há total; título, "Não foi possível carregar os itens." e botão ("Tentar de novo" no Android e no iOS; "Tentar novamente" na Web) estão iguais à referência anterior da mesma plataforma, nas mesmas posições.
14. Erro, só na Web: o botão "Tentar novamente" mede 176 de largura e 48 de altura, tem fundo #6750A4, texto #FFFFFF, cantos totalmente arredondados, está centralizado na horizontal e aparece sem contorno de foco.
