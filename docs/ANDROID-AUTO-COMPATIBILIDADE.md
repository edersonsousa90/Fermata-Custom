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
