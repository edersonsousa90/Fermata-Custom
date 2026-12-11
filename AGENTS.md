# Fermata Custom

Este repositório contém a versão pessoal do Fermata Auto 2.0.2 dedicada ao YouTube no celular. Continue sobre o código existente e preserve a licença GPL-3.0.

## Identidade e restrições

- Repositório `edersonsousa90/Fermata-Custom`. A distribuição usa a variante `auto` ARM64 e o pacote `me.aap.fermata.auto.edersonsousa90`.
- Preserve a chave permanente, os códigos de versão crescentes, a atualização pelo aplicativo, as preferências e a sessão do YouTube. Teste atualização sobre a instalação anterior, sem desinstalá-la nem limpar dados. Mantenha os segredos exclusivamente na configuração de assinatura existente.
- Ambiente de destino: Galaxy S25 Ultra com Android 17, Jeep Renegade Longitude 2024, Uconnect de 8,4 polegadas com firmware FCA_R1L_ARM64_00.62.00.23.00.
- Use APIs documentadas e preserve as proteções de condução. Não exija root, hardware adicional, atualização da central ou mudanças com impacto na garantia. Concentre os ajustes no celular.

## Estado de referência

- A r3 assinada está publicada, no commit `6c9889e`. A r4 está integrada à `master` no merge `9ec66a71b2d93160358de1c6f145760559e95953`. O [Build APK #27](https://github.com/edersonsousa90/Fermata-Custom/actions/runs/48829697001) compilou esse merge. Esse build usa a assinatura de CI para desenvolvimento. O fluxo permanente da r4 ainda precisa ser executado.
- A r4 abre a página inicial do YouTube no início sem estado salvo e exige gesto para reproduzir no celular. Valide também o toque explícito em recomendações, pesquisa e vídeos inline, além de voltar à página inicial e reabrir o app.
- O Android Auto renderiza a interface do serviço `MediaBrowserService`. A categoria **Áudio recente** oferece o item de áudio atual ou a última reprodução se for áudio. Quando o histórico contém apenas vídeos, a lista fica vazia. A [matriz oficial de categorias automotivas](https://developer.android.com/docs/quality-guidelines/car-app-quality#supported-categories) lista streaming de vídeo para Android Automotive OS. No Android Auto projetado, o host controla o layout da interface de mídia, inclusive o espaço oferecido na Uconnect. As entradas antigas de projeção no código não constituem uma API pública de vídeo.

## Ajustes após a r4

- O tema principal em **Automático** agora usa o fluxo de recriação existente quando muda o modo noturno do Android. Temas fixos preservam o comportamento anterior. O WebView do YouTube mantém sua preferência própria de aparência.
- A restauração da página no celular agora faz uma única navegação, evitando iniciar o carregamento da página inicial imediatamente antes de restaurar um endereço salvo.
- A categoria **Áudio recente** inclui um subtítulo em português e inglês que explica o conteúdo disponível. A exibição do subtítulo depende do host.

## Compilação e validação

- `depends/utils` está versionado diretamente e não há gitlinks ativos. Os workflows já fazem checkout recursivo para suportar submódulos futuros.
- Use o Gradle Wrapper, JDK 17 em CI e Android SDK 36. Use `NO_GS=true`, `-PABI=arm64-v8a`, `-PAPP_NAME="Fermata Custom"` e `-PAPP_ID_SFX=.edersonsousa90` com `fermata:packageAutoReleaseUniversalApk`. No Windows, chame `gradlew.bat`. Em 11/12/2026 o SDK local tinha a plataforma 37.0 e o download do Wrapper 9.7.1 falhou na resolução DNS. O SDK local inclui ADB e DHU 2.0. O ADB não listou telefone disponível para teste.
- Em 11/12/2026, o APK público da r3 foi verificado com `apksigner` e `aapt`. O arquivo corresponde ao SHA-256 publicado, contém ARM64 e declara o pacote personalizado com código 271. O REA leu o manifesto e identificou a classe do serviço de mídia via JADX 0.8.0. O Apktool 3.0.3 decodificou os recursos da r3 via REA.
- A verificação local de sintaxe Java e recursos XML dos ajustes passou. A tentativa de executar um AVD separado parou na aceleração de hardware. O DHU iniciou em modo de teste, mas não conseguiu se conectar a um servidor da unidade principal. O primeiro daemon ADB iniciou sem dispositivos e as tentativas seguintes falharam ao estabelecer a conexão com o daemon. Os testes em execução permanecem pendentes.
- Use a r4 assinada para testar a atualização sobre a r3. Confira o certificado, pacote, versão, ARM64 e checksum antes de instalar. Verifique a sessão do YouTube e as preferências após atualizar, a abertura sem vídeo automático, o toque para iniciar a reprodução e o tema claro/escuro com o app aberto. O APK comum de CI deve ficar restrito a uma instalação de teste separada.
- Teste o catálogo e os controles no DHU com o telefone autorizado, depois repita com o veículo estacionado. Consulte `tools/windows/test-android-auto.ps1` e `tools/windows/diagnose-media.ps1`. Registre se a Uconnect mostra o subtítulo, o layout e as transições de tema do host.
- O fluxo [Publish signed Custom APK](https://github.com/edersonsousa90/Fermata-Custom/actions/workflows/publish-custom.yml) roda manualmente em `master`. Para a r4 use `custom-v2.0.2-r4` (código 272) no commit de referência. Ele gera um APK assinado e um rascunho. Publique apenas após validar o APK, a atualização no aparelho e a integração automotiva.
