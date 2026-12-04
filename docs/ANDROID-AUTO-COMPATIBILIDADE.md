# Validação Android Auto

O APK personalizado instala e abre no telefone, mas não aparece no inicializador do Android Auto. O original instalado por AAAD aparece. A causa exata ainda não foi isolada.

## Identidade e compilação

- Preservar o identificador personalizado e a assinatura; não substituir o aplicativo original.
- Confirmar que o SHA da execução corresponde ao commit candidato, e não ao master anterior.
- Inspecionar o manifesto final do APK, a variante auto, o serviço MediaBrowserService e os metadados automotivos.
- Registrar certificado, versão e SHA256 do APK.

## Compatibilidade

Testar a integração de mídia por APIs documentadas e vídeo somente em condições estacionadas suportadas pela plataforma. Não simular identidade de outro aplicativo nem contornar restrições de condução. O reconhecimento pelo host depende também das políticas de distribuição e aprovação do Android Auto.

## Critérios de aceite

- Instalação e atualização no telefone sem perda de dados.
- Reconhecimento do aplicativo de mídia pelo host em ambiente de teste suportado.
- Teste estacionado no veículo, sem alterações na central.
- Não publicar a versão até confirmar compilação e assinatura.

## Resultado observado na r1 e identificação na r2

A captura do inicializador no telefone mostra dois serviços chamados Fermata Media Service, mas somente o Fermata Auto original como interface principal. Isso é evidência de descoberta de dois serviços de mídia; não prova funcionamento da reprodução nem identifica isoladamente o pacote de cada serviço.

Na r2, o serviço de mídia da variante auto passa a usar o nome Fermata Custom • Áudio e ícone vermelho. O identificador do pacote e a assinatura permanente não mudam. A interface principal continua não validada.

## Teste sem veículo

O Desktop Head Unit (DHU) do SDK Android simula um receptor Android Auto em Windows, Linux ou macOS. Testar a interface de mídia documentada com o telefone conectado ao computador, sem modificar a central do veículo. Conferir a listagem, conexão do MediaBrowserService, estados de reprodução e controles de áudio. O teste real estacionado ainda é necessário.

Referências oficiais:
- https://developer.android.com/training/cars/testing/dhu
- https://developer.android.com/training/cars/testing
- https://developer.android.com/training/cars/parked/video
- https://developer.android.com/training/cars

A categoria de vídeo não é equivalente à categoria de áudio. A documentação oficial consultada não oferece suporte à interface de streaming de vídeo no Android Auto projetado; o suporte de vídeo estacionado descrito é para Android Automotive OS. Não classificar a interface de vídeo como navegação ou mídia de áudio para tentar contornar essa limitação.

## Teste da r2 — 04/12/2026

No DHU oficial para Windows, o serviço com ícone vermelho do Custom abriu a biblioteca nativa do Android Auto com Pastas, Favoritos, Lista de Reprodução e TV. A tela principal do YouTube ainda não apareceu; não foi confirmada reprodução de áudio.

## Candidato r3

O serviço fornece uma hierarquia separada para o cliente Android Auto (com.google.android.projection.gearhead), usando onGetRoot e onLoadChildren. A única categoria é Áudio recente. Ela apresenta o item de áudio atual ou o último item reproduzido, somente se identificado como não vídeo; não inventa conteúdo nem converte vídeos em itens de áudio. A pesquisa genérica não é anunciada nessa hierarquia. A biblioteca original e os dados permanecem intactos para outros clientes. Isso é uma alteração da apresentação, não um mecanismo de restrição de reprodução nem uma implementação do YouTube para Android Auto.

Referência: https://developer.android.com/training/cars/media/create-media-browser/content-hierarchy

Validação no DHU:
1. Confirmar que o Custom apresenta apenas a categoria Áudio recente.
2. Sem histórico de áudio, verificar o estado vazio normal.
3. Com arquivo de áudio legítimo reproduzido no telefone, verificar título, item e controles; confirmar que vídeo não aparece nessa categoria.
4. Confirmar que o aplicativo original continua com suas categorias.
5. Verificar que abrir o serviço não inicia reprodução por si só.
6. Conferir o registro Media browser connected e o nome do cliente se a hierarquia anterior permanecer.
