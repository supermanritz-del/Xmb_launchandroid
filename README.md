# XMB Launcher Android (PS1 & PSP)

Frontend estilo **XMB (XrossMediaBar)** para Android feito em Kotlin + Jetpack Compose, focado em abrir jogos de **PS1 (DuckStation)** e **PSP (PPSSPP)**.

## Como gerar o APK pelo GitHub (sem Android Studio)
1. Crie um repositório novo no GitHub.
2. Extraia o conteúdo deste ZIP e envie todos os arquivos para a raiz do repositório (mantenha a pasta `.github/workflows/build.yml`).
3. Vá na aba **Actions** do seu repositório.
4. O workflow **Build Android APK** vai rodar automaticamente e gerar o arquivo `XMB-Launcher-Debug.apk` nos **Artifacts**.
5. Baixe, extraia e instale no seu Android!

## Navegação
- **Setas / D-Pad Esquerda & Direita:** Troca entre Categorias (Configurações, PS1, PSP).
- **Setas / D-Pad Cima & Baixo:** Seleciona o jogo.
- **Botão A / Enter / Toque:** Inicia o jogo no emulador correspondente.
