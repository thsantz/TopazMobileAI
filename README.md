# Topaz Mobile AI — Android 0.3.0

Aplicativo Android nativo em Kotlin + Jetpack Compose, independente e sem vínculo oficial com a Topaz Labs.

## Dispositivos-alvo
- Redmi Pad Pro (Android 16, 8 GB RAM)
- Samsung Galaxy S23 (Snapdragon 8 Gen 2)

## Implementado nesta base
- Seletor de vídeo Android (Storage Access Framework).
- Leitura de MIME, largura, altura, duração, rotação e bitrate quando fornecido.
- Extração de um quadro real de prévia em 1 segundo via MediaMetadataRetriever.
- Diagnóstico inicial de codecs AVC/HEVC/VP9, separando codecs de hardware quando a API informa essa característica.
- Interface responsiva para celular e tablet.

## Ainda não implementado
- Não há inferência de IA.
- Não há upscale, denoise, restauração facial, interpolação nem exportação.
- Seletores de escala e perfil são apenas elementos de interface.
- Diagnóstico de codecs não garante suporte a qualquer resolução, perfil ou bitrate.

## Próximas etapas
1. Importação e validação de modelos abertos compatíveis.
2. Integração do motor NCNN Android, com Vulkan e fallback de CPU.
3. Inferência de teste em imagem estática.
4. Processamento de vídeo por quadros e tiles, após validar qualidade e memória.

## Compilação
- Android Studio
- JDK 17
- Gradle/Android Gradle Plugin conforme os arquivos do projeto
- Abrir a raiz do repositório e sincronizar o Gradle

Este repositório contém código-fonte, não APK. A build ainda precisa ser compilada e testada em dispositivos reais.

## Licenciamento de modelos
O projeto não copia modelos proprietários do Topaz Video AI. Pesos de modelos externos só serão incluídos quando a licença de redistribuição e uso estiver confirmada.