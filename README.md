# Ghoul Mod 1.16.5 (Forge 36.2.39)

Projeto-fonte para Minecraft 1.16.5. Esta versão remove meio-ghoul e Kakuja, conforme solicitado.

## Regras implementadas no código
- Ao entrar pela primeira vez em um mundo, o servidor sorteia 50% ghoul / 50% humano (configurável em `config/ghoulmod-common.toml`).
- Ghouls escolhem uma classe: Aleatório, Ukaku, Koukaku, Rinkaku ou Bikaku. A escolha é única nesta versão.
- A tela de seleção abre ao entrar no mundo e pode ser reaberta com C.
- R alterna Kagune; V alterna Kakugan; K mostra atributos. Teclas são configuráveis no menu Controles.
- Sangue é consumido ao ativar/manter Kagune. `/ghoul comer` consome carne bovina, suína, de frango, carneiro ou coelho (crua/cozida) e recupera sangue.
- Mantidos atributos, pontos por abates, RC, sanidade, surtos e rejeição por estágio.
- Kakuja e meio-ghoul foram removidos temporariamente.

## Comandos
- `/ghoul status`
- `/ghoul kagune`
- `/ghoul kakugan`
- `/ghoul comer`
- `/ghoul distribuir forca|durabilidade|kagune|sanidade`
- `/ghoul escolher aleatorio|ukaku|koukaku|rinkaku|bikaku`

## Compilar
Requer JDK 8 e Gradle 7.3.3 (compatível com ForgeGradle 5.1). Execute `gradle build`; o JAR (já reofuscado, pronto para a pasta `mods`) será criado em `build/libs`.

Sem instalar nada: envie esta pasta para um repositório do GitHub e rode a ação **Build Ghoul Mod** (aba Actions). O JAR aparece como artefato ao final.

**Estado de validação:** o código foi revisado e corrigido contra a API do Minecraft 1.16.5 / Forge 36.2.39 (imports e métodos que eram de versões mais novas foram trocados), mas ainda **não foi compilado nem testado dentro do Minecraft**, pois o ambiente de edição não tem acesso ao Maven do Forge. A renderização 3D do Kagune e a textura dos olhos ainda não estão implementadas; os sistemas lógicos e a tela/teclas estão no código.
