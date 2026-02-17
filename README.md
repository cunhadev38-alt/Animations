# Mod de Vampirismo (Minecraft 1.21.1 - Fabric)

Este projeto cria uma base de mod de vampirismo para versão recente do Minecraft.

## Como baixar e usar

Hoje o projeto está como **código-fonte**. Então você tem 2 opções:

1. **Baixar o código** (botão `Code > Download ZIP` no GitHub) e compilar.
2. **Clonar com Git**:

```bash
git clone <url-do-repositorio>
cd Animations
```

Depois, gere o `.jar` com:

```bash
./gradlew build
```

O arquivo final fica em:

- `build/libs/vampirismo-0.1.0.jar`

Para instalar no Minecraft:

1. Instale o **Fabric Loader** para `1.21.1`.
2. Coloque o `fabric-api` na pasta `mods`.
3. Coloque também o `vampirismo-0.1.0.jar` na pasta `mods`.
4. Inicie o jogo com o perfil Fabric.

## Mecânicas implementadas

- Transformar jogador em vampiro por comando.
- Sistema de **sede de sangue** (0-100) com scoreboard.
- Buffs noturnos para vampiros com pouca sede.
- Penalidades para vampiros com sede alta.
- Vulnerabilidade ao sol (pega fogo sob luz direta).

## Comandos

Todos os comandos exigem nível de permissão 2.

- `/vampiro tornar <ativo>`
  - `true`: transforma você em vampiro.
  - `false`: remove vampirismo.
- `/vampiro alimentar <valor>`
  - reduz a sede de sangue.
- `/vampiro status`
  - mostra estado de vampiro e sede atual.

## Rodando localmente

Servidor:

```bash
./gradlew runServer
```

Cliente:

```bash
./gradlew runClient
```

## Próximos passos sugeridos

- Adicionar item "frasco de sangue" para alimentar.
- Incluir árvore de habilidades vampíricas.
- Criar caçadores e armas sagradas.
- Integrar progressão com bosses.
