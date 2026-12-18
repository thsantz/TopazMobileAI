# Topaz Mobile AI — Android 0.4.1

Aplicativo Android nativo em Kotlin + Jetpack Compose, independente e sem vínculo oficial com a Topaz Labs.

## Dispositivos-alvo
- Redmi Pad Pro (Android 16, 8 GB RAM)
- Samsung Galaxy S23 (Snapdragon 8 Gen 2)

## Implementado
- Seleção de vídeo pelo Storage Access Framework.
- Leitura de MIME, dimensões, duração, rotação e bitrate quando disponível.
- Extração de quadro de prévia via MediaMetadataRetriever.
- Diagnóstico inicial de codecs AVC/HEVC/VP9.
- Interface adaptável a celular e tablet.
- Biblioteca local para importar pares de modelo NCNN `.param` + `.bin`.
- Validação de extensão, nome-base, arquivos não vazios e limite de 1 GB por arquivo.
- Cópia para armazenamento interno privado do aplicativo.
- Cálculo e cache de SHA-256 dos dois arquivos importados.
- Diagnóstico do aparelho: Android/API, ABIs, núcleos lógicos, RAM total/disponível e recursos Vulkan anunciados.
- Exportação do diagnóstico do aparelho para a área de transferência.

## Limitações importantes
- A biblioteca importa e cataloga arquivos; não interpreta a arquitetura interna do modelo.
- A detecção Vulkan mostra apenas recursos anunciados pelo Android; não comprova compatibilidade do driver nem execução de camadas NCNN.
- Nenhuma inferência de IA, upscale, redução de ruído, restauração facial ou exportação de vídeo está funcional ainda.
- Seletores de escala e perfil continuam sendo apenas interface.
- Não copie pesos proprietários do Topaz Video AI. Só utilize modelos cuja licença permita seu uso.

## Próxima etapa
Integrar o runtime NCNN para Android, primeiro com uma inferência de imagem estática pequena e controlada; depois validar Vulkan e fallback de CPU nos aparelhos-alvo antes de iniciar processamento de vídeo.

## Compilação
- Android Studio
- JDK 17
- Android Gradle Plugin conforme `build.gradle.kts`
- Abrir o repositório e sincronizar o Gradle.

O repositório contém código-fonte, não APK. A versão 0.4.1 precisa ser compilada e testada em aparelhos reais.
