# Biblioteca de modelos — Topaz Mobile AI

## Formato de importação

A versão 0.4.0 aceita dois arquivos por modelo:
- `nome-do-modelo.param`
- `nome-do-modelo.bin`

Os dois arquivos devem ter exatamente o mesmo nome-base. Selecione os dois juntos no seletor de documentos Android.

## O que o app faz

1. Confere se foram escolhidos exatamente dois arquivos.
2. Identifica um arquivo `.param` e um `.bin`.
3. Confere se os nomes-base coincidem.
4. Recusa arquivos vazios e arquivos individuais acima de 1 GB.
5. Copia os arquivos para o armazenamento interno privado do aplicativo.
6. Calcula SHA-256 para ambos e guarda os hashes em um manifesto local.
7. Exibe o modelo instalado, tamanho e prefixos dos hashes.

## O que isso ainda não significa

Importar não comprova que o modelo seja compatível com NCNN, que suas camadas sejam suportadas pelo backend Vulkan, nem que o modelo possa executar. O app ainda não contém o runtime NCNN nem o código de inferência.

## Segurança e licenciamento

Use apenas pesos que você tenha direito de usar. Esta biblioteca não extrai nem redistribui modelos proprietários de outros aplicativos. O app armazena os arquivos importados localmente e não os envia para a nuvem.

## Próximo marco técnico

- Integrar NCNN como biblioteca nativa Android/arm64.
- Carregar um modelo de teste aberto com licença compatível.
- Executar inferência em uma imagem estática.
- Comparar CPU e Vulkan, medindo tempo, memória e qualidade.
- Só depois avançar para quadros de vídeo e processamento em tiles.
