# Meu Treino — app Android para acompanhar treinos de academia

App simples, offline, feito em Kotlin + Jetpack Compose + Room (banco local).

## O que ele faz

- **Treinos por dia/tipo:** crie Treino A, B, C… com nome e tipo (ex.: `Treino A — Costas/bíceps`).
- **Exercícios com séries/reps:** cada exercício tem nome, séries e repetições — aparece como `3/10`.
- **Histórico de peso:** em cada exercício, registre o peso usado no dia. O app mostra o último peso e todo o histórico com data.
- **Anotações:** espaço livre por treino e por exercício para dicas de execução, lembretes e observações.
- **Editar e excluir:** treinos, exercícios, pesos e anotações podem ser editados ou apagados.

### Dados que já vêm carregados

Na primeira abertura, o app já traz o **Treino A (Costas/bíceps)** do seu print do Google Keep:

- Remada baixa aberta — 3/10 — 32kg, 36kg, 41kg
- Remada triângulo — 3/10 — 32kg, 36kg, 36kg, 41kg
- Puxada frente aberta — 3/10 — 39kg, 47,3kg
- Pulldown corda — 3/10 — 27kg, 32kg, 36kg, 34,3kg
- Rosca martelo — 3/10 — 5kg, 6kg, 8kg, 9kg

Com as anotações de execução de cada um. É só abrir o Treino A e conferir — depois crie os treinos B, C… pelo botão `+`.

## Estrutura do projeto

```
meu-treino-app/
  settings.gradle.kts
  build.gradle.kts
  gradle.properties
  gradle/wrapper/gradle-wrapper.properties
  app/
    build.gradle.kts
    proguard-rules.pro
    src/main/AndroidManifest.xml
    src/main/java/com/guilherme/meutreino/
      MainActivity.kt            # Telas em Compose: treinos, exercícios, histórico
      data/Database.kt           # Room: Treino, Exercicio, PesoHistorico + DAO
      ui/TreinoViewModel.kt      # Lógica + dados iniciais do Treino A
    src/main/res/values/
      strings.xml
      themes.xml
```

- Pacote: `com.guilherme.meutreino`
- `compileSdk 34`, `minSdk 26`, `targetSdk 34`, Java/Kotlin 17
- Dependências: Compose BOM 2024.09.00, Material 3, Room 2.6.1 (KSP)

## Como compilar no Android Studio — passo a passo

### 1. Pré-requisitos

- Android Studio Ladybug (2024.2.1) ou mais novo — baixe em https://developer.android.com/studio
- Internet na primeira abertura (para baixar o Gradle e as dependências)
- Um celular Android com depuração USB ligada **ou** um emulador criado no Android Studio

### 2. Abrir o projeto

1. Descompacte o arquivo `meu-treino-app.zip`.
2. No Android Studio, clique em **Open**.
3. Selecione a pasta `meu-treino-app` (a que contém `settings.gradle.kts`) e clique em **OK**.
4. Aguarde a sincronização do Gradle terminar — aparece “Gradle sync finished” no rodapé. Na primeira vez pode demorar alguns minutos.
   - Se pedir para instalar o Android SDK / aceitar licenças, aceite e aguarde.

> Não abra a pasta `app` sozinha: abra sempre a pasta raiz `meu-treino-app`.

### 3. Rodar no celular ou no emulador

**No celular (recomendado para testar na academia):**

1. No celular, ative **Opções do desenvolvedor > Depuração USB**.
2. Conecte o celular ao computador com o cabo USB e autorize a depuração na tela do celular.
3. No Android Studio, no topo, escolha o seu celular na lista de dispositivos.
4. Clique no botão verde **Run ▶** (ou `Shift + F10`).

**No emulador:**

1. Vá em **Tools > Device Manager > Create Device**, escolha um aparelho (ex.: Pixel 7) e uma imagem de sistema, e crie o emulador.
2. Selecione o emulador na lista de dispositivos e clique em **Run ▶**.

O app vai abrir com o nome **Meu Treino** e o Treino A já carregado.

### 4. Gerar o APK para instalar

1. No menu, clique em **Build > Build App Bundle(s) / APK(s) > Build APK(s)**.
2. Aguarde a mensagem “APK(s) generated successfully” e clique em **locate**.
3. O arquivo fica em:

```
app/build/outputs/apk/debug/app-debug.apk
```

4. Copie esse `.apk` para o celular (por cabo, Google Drive, WhatsApp — como arquivo — ou e-mail) e toque nele no celular para instalar.
5. Se o Android perguntar, permita **“Instalar apps desconhecidos”** para o app que está abrindo o arquivo (Arquivos, Chrome, WhatsApp etc.).

> Esse é um APK de debug, feito para uso pessoal/teste. Não é um APK assinado para publicar na Play Store.

## Como usar no dia a dia

1. Na tela inicial, toque no treino do dia (ex.: Treino A).
2. Toque no exercício que vai fazer.
3. Depois de cada exercício, digite o peso em **“Peso (kg)”** e toque em **Salvar**. Use vírgula ou ponto: `47,3` funciona.
4. O último peso e o histórico ficam visíveis logo abaixo, com a data.
5. Para mudar séries/reps ou anotações, use o ícone de lápis ✏️ no exercício. Para criar um treino novo, use o `+` na tela inicial.

Os dados ficam salvos no próprio celular (banco local), sem conta e sem internet.

## Se der erro

- **“Gradle sync failed” / “SDK not found”:** vá em **File > Settings > Appearance & Behavior > System Settings > Android SDK**, instale o **Android SDK Platform 34** e o **Android SDK Build-Tools 34**, e sincronize de novo (**File > Sync Project with Gradle Files**).
- **“JDK / Java version”:** o Android Studio já traz o JDK 17 embutido. Não troque o JDK do projeto.
- **“KSP / Room” travando na primeira build:** faça **Build > Clean Project** e depois **Build > Rebuild Project**.
- **Celular não aparece:** troque o cabo/porta USB, confira se a depuração USB está ligada e se você autorizou o computador no celular.
- **APK não instala:** confira se já existe uma versão do app instalada com outra assinatura — desinstale a antiga e instale de novo.

## Próximos passos possíveis

- Treinos B, C e D com os seus exercícios
- Gráfico de evolução de peso por exercício
- Cronômetro de descanso entre séries
- Backup/exportação dos dados
