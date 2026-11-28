# Fermata Custom — instalação e versões

## Teste inicial

1. Baixe o artefato ARM64 de uma compilação concluída com sucesso.
2. Extraia o ZIP e instale o APK no Android. Mantenha o aplicativo original como reserva.
3. Com o veículo estacionado, conecte o Android Auto e verifique se o aplicativo aparece e abre pelos meios oficialmente suportados.
4. Teste a abertura no YouTube, o menu de configurações e os modos claro, escuro e automático.
5. Registre falhas, versão do Android e versão do APK. Não altere a central nem contorne restrições de segurança.

## Assinatura permanente

O workflow existente aceita os segredos CI_KEYSTORE (keystore codificado em Base64), CI_ALIAS, CI_KEY_PWD e CI_KEYSTORE_PWD. Gere uma chave de release localmente com o keytool do JDK, guarde cópia protegida fora do repositório e configure os valores em Settings > Secrets and variables > Actions. Nunca publique a chave, senhas ou Base64 em commits, issues ou logs.

Configure também a variável de repositório CUSTOM_CERT_SHA256 (em Actions > Variables) com a impressão digital SHA-256 do certificado público da chave. Consulte-a localmente com `keytool -list -v -keystore fermata-custom.jks`. A impressão digital pública não é a chave privada. O workflow recusa certificados divergentes, pacote incorreto, versão incorreta ou ausência de ARM64. Não compartilhe senhas nem o arquivo da chave no chat.

O workflow de publicação é executado manualmente a partir de master, depois da revisão da branch candidata. Use uma tag como custom-v2.0.2-r1 e revise o release em rascunho antes de publicar.

Preserve o identificador do pacote e a chave nas versões futuras. Se a assinatura do APK experimental for diferente, uma reinstalação inicial poderá ser necessária; exporte preferências quando possível. Não desinstale antes de verificar a necessidade.

## Distribuição

Publicar APK ARM64 e notas de versão em GitHub Releases somente após compilação e testes. Manter o código-fonte correspondente e avisos GPL-3.0. A instalação direta no telefone não garante reconhecimento pelo Android Auto.
