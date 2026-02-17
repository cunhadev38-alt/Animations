# Mod de Vampirismo (Minecraft 1.21.1 - Fabric)

Este projeto cria uma base de mod de vampirismo para versão recente do Minecraft.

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

```bash
./gradlew runServer
```

ou cliente:

```bash
./gradlew runClient
```

## Próximos passos sugeridos

- Adicionar item "frasco de sangue" para alimentar.
- Incluir árvore de habilidades vampíricas.
- Criar caçadores e armas sagradas.
- Integrar progressão com bosses.
