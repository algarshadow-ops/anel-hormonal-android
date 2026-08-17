# Anel Hormonal — app Android nativa

App nativa (WebView + ponte Java) para gestão do ciclo do anel vaginal hormonal:
calendário, lembretes, histórico de ciclos e exportação de dados.

Ao contrário da primeira versão (PWA instalada via TWA), este `.apk` é **totalmente autónomo**:
todos os ficheiros da app (HTML/CSS/JS/ícones) estão empacotados dentro do próprio pacote,
em `app/src/main/assets/www/`. Não depende de nenhum site online para funcionar.

## Como obter o .apk

Este repositório tem um workflow do GitHub Actions (`.github/workflows/build-apk.yml`)
que compila automaticamente um `.apk` de debug (pronto a instalar por sideload) a cada
push para `main`. Vai a **Actions** → escolhe a execução mais recente → descarrega o
artefacto `anel-hormonal-apk`.
