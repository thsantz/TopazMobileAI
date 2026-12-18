# Topaz Mobile AI

Aplicativo Android independente para restauração e upscale local de imagens e vídeos, inspirado em fluxos de trabalho de aprimoramento de vídeo. Não é um produto oficial nem afiliado à Topaz Labs.

## Dispositivos-alvo
- Redmi Pad Pro (Android 16, 8 GB RAM)
- Samsung Galaxy S23 (Snapdragon 8 Gen 2)

## Estado do projeto
O código-fonte inicial 0.3.0 existe em um pacote separado e será importado para este repositório em seguida. Esta primeira publicação apenas inicializa a documentação do repositório.

### Planejado
- Inspeção de vídeos e prévia de quadros.
- Diagnóstico de codecs Android.
- Biblioteca local para modelos compatíveis com NCNN.
- Motor nativo NCNN com Vulkan e fallback de CPU.
- Processamento por blocos (*tiling*) para controlar memória.
- Testes de qualidade e desempenho em dispositivos reais.

## Limitações atuais
Nenhuma inferência de IA, upscale, restauração ou exportação deve ser considerada funcional até que o motor seja integrado e validado. Modelos proprietários do Topaz Video AI não serão copiados; serão usados modelos abertos ou devidamente licenciados.

## Build
Projeto Android nativo em Kotlin/Jetpack Compose. As instruções de compilação serão completadas após importar o código-fonte inicial.
