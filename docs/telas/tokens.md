# Tokens de design

Valem para Android, iOS e Web. Unidades: dp no Android e no iOS (no iOS, 1 dp = 1 pt), sp para texto no código Compose, px CSS na web.

## Cores

O app usa só o tema claro. **O tema escuro está apenas documentado**: nenhuma plataforma o implementa, e nenhuma tela deve mudar com o tema escuro do sistema.

| Token | Claro | Escuro (só documentado) | Uso |
|---|---|---|---|
| `cor-fundo` | #FFFFFF | #141218 | Fundo da tela |
| `cor-texto-principal` | #1D1B20 no Android; #1C1B1F no iOS e na Web | #E6E0E9 | Título, nome do item, mensagem de erro |
| `cor-texto-secundario` | #616161 | #BDBDBD | Total, quantidade do item, mensagem de vazio |
| `cor-esqueleto` | #E0E0E0 | #36343B | Blocos do estado carregando |
| `cor-primaria` | #6750A4 | #D0BCFF | Fundo do botão; contorno de foco do botão na Web |
| `cor-sobre-primaria` | #FFFFFF | #381E72 | Texto do botão |

Os dois valores de `cor-texto-principal` registram o que o código atual já mostra.

A referência iOS atual mede #63519F nos pixels do botão, embora o código use a cor primária do Material 3. A causa não foi verificada. O token continua #6750A4.

Contraste (calculado pelos valores hex):

| Par | Claro | Escuro |
|---|---|---|
| `cor-texto-secundario` sobre `cor-fundo` | 6,19:1 | 9,90:1 |
| `cor-texto-principal` sobre `cor-fundo` | 17,07:1 (Android); 17,13:1 (iOS e Web) | 14,35:1 |
| `cor-sobre-primaria` sobre `cor-primaria` | 6,44:1 | 7,71:1 |

`cor-esqueleto` não é usada em texto.

## Tipografia

Android e iOS usam a tela Compose compartilhada e a fonte padrão do Compose em cada plataforma. A Web usa `system-ui, sans-serif`, exceto no texto do botão, que usa a fonte padrão de botão do navegador (o código atual não herda a fonte da página). O desenho das letras e a largura do texto podem variar entre plataformas.

| Token | Tamanho (sp / pt / px) | Peso | Altura de linha | Compose | Web |
|---|---|---|---|---|---|
| `texto-titulo` | 28 | 400 | 36 no Android e no iOS; `normal` na Web | `typography.headlineMedium` | `font-size: 28px` |
| `texto-total` | 14 | 400 | 20 nas três plataformas | `typography.bodyMedium` | `font-size: 14px; line-height: 20px` |
| `texto-corpo` | 16 | 400 | 24 no Android e no iOS; `normal` na Web | `typography.bodyLarge` | padrão do navegador (16px) |
| `texto-botao` | 14 no Android e no iOS; 16 na Web | 500 no Android e no iOS; 400 na Web | 20 no Android e no iOS; `normal` na Web | `typography.labelLarge` | `font-size: 16px` |

Espaçamento entre letras: no Android e no iOS, o do estilo Compose indicado; na Web, `normal`.

## Espaçamentos

| Token | Valor (dp / pt / px) | Uso |
|---|---|---|
| `esp-4` | 4 | Entre o título e o total |
| `esp-8` | 8 | Entre linhas da lista e entre blocos do esqueleto |
| `esp-16` | 16 | Margem da tela; do total à lista; do título ao conteúdo sem total; da mensagem de erro ao botão |
| `esp-24` | 24 | Margem lateral interna do botão |
| `esp-160` | 160 | Distância do título à mensagem nos estados vazio e erro, só na Web |

## Raios

| Token | Valor (dp / pt / px) | Uso |
|---|---|---|
| `raio-8` | 8 | Blocos do esqueleto |
| `raio-24` | 24 | Botão com 48 de altura (cantos totalmente arredondados) |

## Tamanhos

| Token | Valor (dp / pt / px) | Uso |
|---|---|---|
| `altura-linha-item` | 56 | Linha da lista e bloco do esqueleto |
| `altura-botao` | 48 | Altura do botão; na Web, altura mínima |
| `largura-maxima-web` | 480 | Largura máxima do conteúdo na Web, sem contar a margem da tela |
