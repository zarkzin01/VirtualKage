# VirtualKage

Ambiente de desktop híbrido para Android, com identidade visual rosa, branca e preta. Projeto nativo em Kotlin + Jetpack Compose.

## O que está implementado

- Área de trabalho responsiva para celular e telas largas, com menu iniciar, barra inferior e atalhos.
- Catálogo dos aplicativos que o Android disponibiliza como inicializáveis.
- Atalhos fixados persistidos localmente com Room; é possível abrir e desafixar os aplicativos.
- Navegador WebView com pesquisa/endereço, voltar, avançar, atualizar, favoritos e histórico local.
- Disco C: virtual e privado no armazenamento interno do app; criação de pastas, navegação, importação/exportação via seletor Android, renomeação e exclusão de arquivos.
- Seis papéis de parede em gradiente, com seleção persistida no aparelho.
- Identidade VK em gradiente rosa e interface adaptável.
- GitHub Actions para gerar o APK de depuração e executar os testes unitários.

## Limitações importantes do Android

- O VirtualKage não é um sistema operacional e não substitui o Android.
- Os aplicativos externos são iniciados pelo Android como atividades normais. Eles não são incorporados como janelas internas do VirtualKage; isso depende de APIs e permissões de sistema que aplicativos comuns não possuem.
- Não há mapeador nem integração Shizuku neste projeto.
- O disco C: é uma área privada do VirtualKage, não representa nem modifica as partições reais do aparelho.
- O navegador é baseado em WebView; não possui sincronização de contas, extensão de navegador ou modo anônimo isolado.
- A listagem de aplicativos respeita as regras de visibilidade de pacotes do Android e pode variar conforme a versão/fabricante.

## Compilar pelo GitHub

1. Envie o conteúdo desta pasta para a raiz do seu repositório GitHub.
2. Abra a aba **Actions** e execute o fluxo **Android Debug Build** (ou faça um push na branch `main`/`master`).
3. Quando terminar, abra a execução concluída e baixe o artefato `virtualkage-debug-apk`.
4. O APK gerado é de depuração (`app-debug.apk`), não uma versão assinada para publicação.

Configuração de build: JDK 17, Gradle 8.9, Android Gradle Plugin 8.7.3 e Android SDK 35.
