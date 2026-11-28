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
