/*
 * Signalio
 * Copyright (C) 2026 Signalio Contributors
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * Portions derived from WiFiAnalyzer (VREM Software Development, GPL-3.0+)
 * and Metrolist (GPL-3.0). See THIRD_PARTY_LICENSES.md.
 */
package app.signalio.ui.i18n

import app.signalio.core.util.Country
import app.signalio.data.device.AdapterType
import app.signalio.data.device.DeviceField
import app.signalio.data.device.DeviceSectionKind
import app.signalio.data.prefs.AppLanguage
import app.signalio.data.prefs.DistanceUnit
import app.signalio.data.prefs.FontOption
import app.signalio.data.prefs.SignalUnit
import app.signalio.data.prefs.SpeedUnit
import app.signalio.data.prefs.ThemeMode
import app.signalio.data.prefs.ThemePaletteStyle
import app.signalio.domain.analysis.Insight
import app.signalio.domain.analysis.InsightKind
import app.signalio.ui.navigation.Tab
import kotlin.math.round

private fun Float.r1(): String = (round(this * 10f) / 10f).toString()

/** Portuguese strings. Any member not overridden here falls back to English. */
object PtStrings : Strings by EnStrings {
    override val accentColor = "Cor de destaque"
    override val accentDesc = "Usada se as cores do sistema estiverem desativadas ou indisponíveis"
    override val adapterConnected = "Conectado"
    override val adapterDisconnected = "Desconectado"
    override val alertBelow = "Conexão abaixo do seu limite de alerta"
    override val alertThreshold = "Limite de alerta"
    override val alertsDesc = "Avisar quando a conexão ficar abaixo de um limite"
    override val alertsTitle = "Alerta de sinal"
    override val all = "Todos"
    override val apsSameName = "Pontos de acesso com este nome"
    override val authentication = "Autenticação"
    override val avgSpeed = "média"
    override val back = "Voltar"
    override val backupDesc = ""
    override val backupTitle = "Backup"
    override val band = "Banda"
    override val bandsUsed = "Bandas usadas"
    override val bestAlternative = "Alternativa"
    override val bssid = "BSSID"
    override val cancel = "Cancelar"
    override val catAboutDesc = "Versão, licenças, créditos, redefinição"
    override val catAppearanceDesc = "Tema, cores, fonte, idioma, animações"
    override val catDataDesc = "Favoritos e dados salvos"
    override val catDeviceDesc = "Componentes, sistema e adaptadores de rede deste dispositivo"
    override val catScanningDesc = "Frequência de atualização, histórico, banda padrão"
    override val catSpeedDesc = "Servidor, duração, histórico"
    override val catUnitsDesc = "Unidades de sinal, distância e velocidade"
    override val centerFreq = "Frequência central"
    override val change = "Alterar"
    override val channel = "Canal"
    override val channelShort = "can."
    override val clearAction = "Limpar"
    override val clearFavBody = "Todas as redes favoritas serão removidas."
    override val clearFavTitle = "Limpar os favoritos?"
    override val clearHistory = "Limpar o histórico"
    override val clearSpeedBody = "Todos os resultados dos testes de velocidade serão excluídos."
    override val clearSpeedHistory = "Histórico de testes de velocidade"
    override val clearSpeedHistoryDesc = "Excluir todos os resultados salvos"
    override val clearSpeedTitle = "Limpar o histórico?"
    override val close = "Fechar"
    override val compactCards = "Cartões de rede compactos"
    override val compactCardsDesc = "Oculta a barra de sinal e os rótulos dos cartões de rede"
    override val connectedPill = "Conectado"
    override val connectionAtTest = "Conexão durante o teste"
    override val connectionTitle = "Conexão"
    override val copied = "Copiado"
    override val countryDesc = "Define os canais Wi-Fi permitidos onde você está"
    override val countryNote = "Dados indicativos do WiFiAnalyzer. A regulamentação muda: confirme com a autoridade local."
    override val countryTitle = "País / região"
    override val credits = "Créditos"
    override val creditsDesc = "Ideias do mapa de calor: wifi-heatmapper e WaveScope (MIT). Fontes: Inter, Maple Mono (OFL)."
    override val customServer = "Servidor personalizado"
    override val dataAttribution = "Dados e imagens do mapa"
    override val dataUsed = "dados usados"
    override val dateLabel = "Data"
    override val defaultBand = "Banda padrão"
    override val defaultBandDesc = "Usada pelo gráfico e pela avaliação de canais"
    override val defaultMap = "Fundo do mapa de calor"
    override val defaultMapDesc = "Mapa exibido atrás do mapa de calor"
    override val deleteEntry = "Excluir este teste"
    override val deviceLoading = "Lendo o hardware…"
    override val deviceRefresh = "Atualizar"
    override val deviceShare = "Copiar ou compartilhar"
    override val deviceUnavailable = "As informações de hardware não estão disponíveis neste dispositivo."
    override val distanceDesc = "Distância estimada até os pontos de acesso"
    override val distanceUnit = "Distância"
    override val dns = "DNS"
    override val done = "Concluído"
    override val download = "Download"
    override val downloadUrlLabel = "Endereço de download (um arquivo grande)"
    override val dynamicColor = "Cores do sistema"
    override val dynamicColorDesc = "Cores do seu papel de parede (Android) ou da cor de destaque do sistema (Windows, macOS, Linux)"
    override val encryption = "Criptografia"
    override val estDistance = "Distância estimada"
    override val exportBackup = "Exportar os ajustes"
    override val exportBackupDesc = "Salvar ajustes e favoritos em um arquivo"
    override val exportHistory = "Exportar o histórico"
    override val exportMenu = "Compartilhar e exportar"
    override val exportPoints = "Exportar medições (CSV)"
    override val favoriteNetworks = "Redes favoritas"
    override val favorites = "Favoritos"
    override val filterSecurity = "Segurança"
    override val filterStrength = "Sinal mín."
    override val font = "Fonte"
    override val fontDesc = "Fonte usada em todo o aplicativo"
    override val freqRange = "Faixa de frequências"
    override val frequency = "Frequência"
    override val gateway = "Gateway"
    override val hiddenNetwork = "(rede oculta)"
    override val hintTapCurve = "Toque em uma curva ou em um nome para destacar uma rede"
    override val historyEmpty = "Seus resultados aparecerão aqui."
    override val historyLength = "Tamanho do histórico"
    override val historyLengthDesc = "Medições mantidas para o gráfico de tempo"
    override val historyTitle = "Histórico"
    override val hmAps = "Pontos de acesso"
    override val hmBestAp = "Melhor AP"
    override val hmChangePlan = "Trocar planta"
    override val hmExportCsvAll = "Exportar medições (CSV, todos os AP)"
    override val hmExportProject = "Salvar o projeto (JSON)"
    override val hmExportSvg = "Exportar o mapa (SVG)"
    override val hmGpsOff = "A localização está desativada ou negada. Toque na planta para posicionar as medições manualmente."
    override val hmHint = "Faça pinça ou role para dar zoom, arraste para mover."
    override val hmMetricAvg = "Média"
    override val hmMetricCov = "Coberto"
    override val hmMetricMax = "Mais forte"
    override val hmMetricMin = "Mais fraco"
    override val hmNoGps = "Toque na planta para posicionar medições (este dispositivo não tem GPS)."
    override val hmNoReadings = "Nenhum ponto de acesso detectado por enquanto."
    override val hmOpacity = "Opacidade"
    override val hmOpenProject = "Abrir um projeto"
    override val hmPlan = "Planta baixa"
    override val hmPlanInvalid = "Não foi possível ler esta imagem."
    override val hmPlanWidth = "Largura da planta"
    override val hmPlanWidthDesc = "Largura real da planta em metros, para distâncias e escala exatas."
    override val hmProjectInvalid = "Este arquivo não é um projeto de mapa de calor do Signalio válido."
    override val hmRemovePlan = "Remover planta"
    override val hmShareSummary = "Compartilhar o resumo"
    override val hmTapToMeasure = "Toque na planta onde você está para medir. Mantenha pressionado um ponto para removê-lo."
    override val hmThreshold = "Limite de cobertura"
    override val hmViewCoverage = "Cobertura"
    override val hmViewSignal = "Sinal"
    override val hmWaiting = "Aguardando o GPS. Funciona melhor ao ar livre ou em grandes espaços abertos."
    override val hmZoomReset = "Recentralizar a visão"
    override val importBackup = "Importar os ajustes"
    override val importBackupDesc = "Restaurar a partir de um backup do Signalio"
    override val importDoneTitle = "Ajustes restaurados"
    override val importFailBody = "Este arquivo não é um backup do Signalio válido."
    override val importFailTitle = "Falha na importação"
    override val includeHistory = "Incluir o histórico de testes"
    override val includeHistoryDesc = "Adicionar os testes de velocidade anteriores ao backup"
    override val infoAlertThreshold = "Comparado ao RSSI (potência do sinal recebido) da rede à qual você está conectado, em dBm. Cerca de −50 dBm é excelente; −67 dBm é o mínimo habitual para chamadas de vídeo e streaming; abaixo de −80 dBm a conexão fica pouco confiável."
    override val infoAuth = "Forma como os dispositivos provam sua identidade: PSK é uma senha compartilhada, SAE é a troca de senha do WPA3 (protegida contra tentativas offline), EAP / 802.1X usa contas individuais (redes corporativas)."
    override val infoCenterFreq = "Ponto médio da faixa de frequências usada pela rede. Com canais de 40 MHz ou mais, difere da frequência do canal principal."
    override val infoChannel = "Um canal é uma faixa numerada de uma banda, em frequência fixa: o canal 6 fica em 2437 MHz, o canal 36 em 5180 MHz. Redes vizinhas devem usar canais diferentes."
    override val infoCountry = "O domínio regulatório define quais canais e potências máximas de transmissão são permitidos. O Signalio o usa apenas para filtrar os canais que sugere; ele não altera nenhuma configuração da sua placa Wi-Fi nem do seu roteador. Os dados são indicativos: confira as regras do seu órgão regulador local."
    override val infoDefaultBand = "Banda exibida primeiro no gráfico e na avaliação de canais.\n2,4 GHz: maior alcance, mas muito congestionada.\n5 GHz: mais rápida, alcance menor.\n6 GHz: Wi-Fi 6E / 7, a menos congestionada; exige hardware compatível."
    override val infoDistance = "Estimada a partir do sinal e da frequência com o modelo de perda em espaço livre. Paredes, móveis e a orientação da antena mudam muito o resultado: leia como uma ordem de grandeza, não como uma medida."
    override val infoDynamicColor = "Android 12 ou superior: as cores seguem o seu papel de parede (Material You).\nWindows, macOS, GNOME e KDE: as cores seguem a cor de destaque do sistema. Ela é lida na inicialização e sempre que a janela recupera o foco, então uma mudança nas configurações do sistema é aplicada quando você volta ao app.\n\nSe a cor do sistema não puder ser lida (por exemplo, em outros desktops Linux), a cor de destaque escolhida abaixo é usada."
    override val infoEncryption = "Criptografia que protege o tráfego: CCMP (AES) é a escolha padrão e segura, GCMP é usado pelo WPA3 e padrões recentes, TKIP está obsoleto."
    override val infoFreqRange = "Espectro usado pela rede: frequência central ± metade da largura. Duas redes se atrapalham quando suas faixas se sobrepõem."
    override val infoHistory = "Número de varreduras mantidas na memória para o gráfico de tempo e as estatísticas do sinal. O tempo coberto depende da frequência de atualização: 120 medições a 1 s dão 2 minutos; a 5 s, dão 10 minutos."
    override val infoOnChannel = "Outros pontos de acesso no mesmo canal. Eles dividem o tempo de transmissão: só um dispositivo fala por vez, o que reduz a velocidade de todos."
    override val infoOverlap = "Pontos de acesso em canais próximos. Em 2,4 GHz, os canais são espaçados de 5 MHz mas têm 20 MHz de largura: dois canais a menos de 5 de distância se sobrepõem em parte (só 1, 6 e 11 são totalmente separados). Uma sobreposição parcial cria interferência, pior do que compartilhar o mesmo canal. Em 5 e 6 GHz, canais de 20 MHz não se sobrepõem."
    override val infoPauseBg = "No computador, nada é analisado enquanto a janela está minimizada: nenhum comando do sistema é executado e o rádio fica em repouso. No Android, nada é analisado quando o app sai da tela. A análise recomeça assim que você volta.\n\nDesative esta opção para continuar gravando com a janela minimizada. O Android limita bastante as varreduras em segundo plano de qualquer forma: você obterá poucos resultados."
    override val infoQuality = "Avaliação baseada apenas no RSSI: excelente a partir de −55 dBm, boa a partir de −66, razoável a partir de −77, fraca a partir de −88, muito fraca abaixo disso. A qualidade real também depende de ruído e interferências, que a maioria das placas não informa."
    override val infoRefresh = "A cada atualização, o app pede ao adaptador Wi-Fi a lista de redes próximas. «Instantâneo» inicia uma nova varredura assim que a anterior termina (no máximo 4 por segundo): o limite real vem do sistema, não do app.\n\nAndroid: um app em primeiro plano pode iniciar cerca de 4 varreduras a cada 2 minutos. Pedidos mais rápidos são ignorados e o app recebe apenas os resultados que o sistema já conhece. No Android 10 ou superior, Opções do desenvolvedor › Limitação da busca de Wi-Fi remove essa restrição.\n\nWindows: o sistema só atualiza sua lista de redes periodicamente (em geral a cada poucos segundos), então atualizar mais rápido devolve principalmente os mesmos dados.\n\nLinux (NetworkManager): cada atualização força uma nova varredura de rádio, o que pode perturbar brevemente a conexão.\n\nUma frequência alta ocupa o tempo todo o processador e o rádio Wi-Fi. Para sessões longas, 5 segundos ou mais é um bom equilíbrio."
    override val infoSecurity = "Proteção anunciada pelo ponto de acesso. WPA3 (SAE) é a mais segura, WPA2 com AES ainda é aceitável, WPA e WEP estão quebrados, e «Aberta» significa sem criptografia. A cadeia bruta de capacidades fornecida pela placa aparece abaixo do nome."
    override val infoStandard = "Geração IEEE 802.11: 802.11n corresponde ao Wi-Fi 4, ac ao Wi-Fi 5, ax ao Wi-Fi 6 / 6E e be ao Wi-Fi 7. As gerações recentes são mais rápidas e lidam melhor com locais congestionados, mas seu dispositivo também precisa ser compatível."
    override val infoStd = "Desvio padrão do sinal no histórico gravado. Um valor baixo (menos de 3 dB) indica um enlace estável; um valor alto revela movimento, interferência ou sinal no limite."
    override val infoStrength = "RSSI (Received Signal Strength Indicator) em dBm: uma escala logarítmica de potência sempre negativa; quanto mais perto de 0, mais forte o sinal. A cada perda de 3 dB, a potência recebida cai pela metade.\n\nA porcentagem é 2 × (dBm + 100), limitada a 0–100 %. É uma aproximação simples: cada fabricante usa sua própria escala.\n\nNo Windows, o sistema fornece apenas uma porcentagem de qualidade, que o Signalio converte em dBm com qualidade / 2 − 100. Esse valor é aproximado."
    override val infoVendor = "Deduzido dos 3 primeiros bytes do BSSID (OUI), atribuídos pelo IEEE a fabricantes de chips e dispositivos. Indica o fabricante do rádio, nem sempre a marca do aparelho. Endereços privados (aleatórios) não têm fabricante."
    override val infoWidth = "Largura do canal: 20, 40, 80 ou 160 MHz. Um canal mais largo é mais rápido, mas ocupa mais espectro: sobrepõe-se mais e tolera pior as interferências. Em 2,4 GHz, 20 MHz costuma ser a melhor escolha."
    override val infoWps = "O WPS (Wi-Fi Protected Setup) permite associar um dispositivo com um botão ou um PIN. O método por PIN tem falhas conhecidas: recomenda-se desativar o WPS no roteador."
    override val insightsTitle = "Diagnóstico"
    override val ipAddress = "Endereço IP"
    override val jitter = "Jitter"
    override val language = "Idioma"
    override val languageDesc = "Idioma do aplicativo"
    override val lastSeen = "Último sinal"
    override val license = "Licença"
    override val licenseDesc = "GPL-3.0 ou posterior. Baseado no WiFiAnalyzer e no Metrolist."
    override val licenseNoteMetrolist = "Os arquivos derivados do Metrolist estão sob GPL-3.0: portanto, o Signalio é distribuído como um todo sob GPL-3.0."
    override val licensesDesc = "Projetos, bibliotecas, fontes e dados usados pelo Signalio"
    override val licensesIntro = "O Signalio é um software livre. Ele se baseia nos trabalhos de código aberto abaixo; cada projeto mantém sua própria licença."
    override val licensesTitle = "Licenças de código aberto"
    override val linkSpeed = "Velocidade do enlace"
    override val liveSpeed = "Velocidade ao vivo"
    override val macInfoBody = "Desde o Android 10, o sistema esconde dos aplicativos o endereço MAC do hardware, e nenhuma permissão permite liberá-lo. O Android também usa um endereço MAC privado diferente para cada rede Wi-Fi. Você pode ver o de uma rede em Configurações › Wi-Fi › sua rede › Avançado › Privacidade / tipo de endereço MAC."
    override val macInfoTitle = "Por que o endereço MAC está oculto?"
    override val macUnavailable = "Endereço MAC oculto pelo Android"
    override val mapOff = "Sem mapa"
    override val mapPlan = "Plano"
    override val mapSatellite = "Satélite"
    override val mapWaitingFix = "O mapa aparece assim que houver uma posição de GPS disponível."
    override val markHere = "Marcar aqui"
    override val measuringLatency = "Medindo a latência..."
    override val nameUnavailable = "Nome indisponível (permissão de localização necessária)"
    override val netCountLabel = "redes"
    override val networkAdapters = "Adaptadores de rede"
    override val networkName = "Rede"
    override val networksNearby = "redes próximas"
    override val no = "Não"
    override val noChannelsAllowed = "Nenhum canal permitido"
    override val noEthernet = "Nenhum adaptador Ethernet detectado"
    override val noMatch = "Nenhuma rede corresponde a este filtro."
    override val noNetworksBand = "Nenhuma rede nesta banda"
    override val noSearchResult = "Nenhuma rede corresponde à sua busca"
    override val notConnected = "Sem conexão Wi-Fi"
    override val notConnectedHint = "Conecte-se a uma rede para ver os detalhes aqui."
    override val onThisChannel = "Redes neste canal"
    override val openSourceLibs = "Bibliotecas"
    override val overlapping = "Redes sobrepostas"
    override val paletteStyle = "Estilo da paleta"
    override val paletteStyleDesc = "Forma de gerar as cores a partir do destaque"
    override val pause = "Pausar"
    override val pauseBackground = "Pausar quando não está visível"
    override val pauseBackgroundDesc = "Interrompe a análise enquanto o app está minimizado ou em segundo plano"
    override val peakSpeed = "pico"
    override val ping = "Ping"
    override val pingAvg = "Ping - médio"
    override val pingMax = "Ping - máximo"
    override val pingMin = "Ping - mínimo"
    override val previewBody = "Suas cores, formas e fonte"
    override val previewTitle = "Pré-visualização"
    override val protocol = "Protocolo"
    override val publicIp = "Seu IP público"
    override val pureBlack = "Preto puro"
    override val pureBlackDesc = "Fundo preto profundo no modo escuro"
    override val qExcellent = "Excelente"
    override val qFair = "Razoável"
    override val qGood = "Boa"
    override val qVeryWeak = "Muito fraca"
    override val qWeak = "Fraca"
    override val quality = "Qualidade"
    override val ratingExcellent = "Excelente"
    override val ratingFair = "Razoável"
    override val ratingGood = "Boa"
    override val ratingPoor = "Baixa"
    override val ready = "Pronto"
    override val recommended = "Recomendado"
    override val record = "Gravar"
    override val reduceMotion = "Reduzir animações"
    override val reduceMotionDesc = "Animações mais suaves e curtas"
    override val refreshHeavy = "Uma atualização rápida consome mais bateria e processador"
    override val refreshInstant = "Instantâneo"
    override val reportTitle = "Relatório Wi-Fi"
    override val resetAction = "Redefinir"
    override val resetBody = "Todos os ajustes voltarão aos valores padrão."
    override val resetSettings = "Redefinir os ajustes"
    override val resetSettingsDesc = "Voltar a todos os valores padrão"
    override val resetTitle = "Redefinir os ajustes?"
    override val resultTitle = "Resultado"
    override val save = "Salvar"
    override val saveCsv = "Salvar como CSV"
    override val saveFile = "Salvar em um arquivo"
    override val saveJson = "Salvar como JSON"
    override val savePdf = "Salvar relatório em PDF"
    override val saveSpeedHistory = "Salvar o histórico de testes"
    override val saveSpeedHistoryDesc = "Mantém os últimos resultados na aba Velocidade"
    override val scanInterval = "Frequência de atualização"
    override val scanIntervalDesc = "Com que frequência as redes próximas são analisadas de novo"
    override val searchNetworks = "Buscar uma rede"
    override val secAbout = "Sobre"
    override val secAccessPoints = "Pontos de acesso"
    override val secAppearance = "Aparência"
    override val secBands = "Bandas usadas"
    override val secChannel = "Canal"
    override val secColors = "Cores"
    override val secData = "Dados"
    override val secDevice = "Meu dispositivo"
    override val secLook = "Estilo e animações"
    override val secNetwork = "Rede"
    override val secScanning = "Análise"
    override val secSecurityDetails = "Detalhes de segurança"
    override val secSignal = "Sinal"
    override val secSpeed = "Teste de velocidade"
    override val secSpeedDetails = "Detalhes"
    override val secUnits = "Unidades"
    override val security = "Segurança"
    override val selectNetwork = "Selecione uma rede para ver os detalhes"
    override val server = "Servidor"
    override val serverHost = "Host do servidor"
    override val serverLocation = "Localização do servidor"
    override val sessionClear = "Apagar a sessão"
    override val sessionExport = "Exportar a sessão"
    override val sessionRecord = "Gravar uma sessão"
    override val sessionScans = "varreduras"
    override val sessionStop = "Parar a gravação"
    override val shareCsv = "Compartilhar como CSV"
    override val shareJson = "Compartilhar como JSON"
    override val shareText = "Compartilhar como texto"
    override val showHidden = "Mostrar redes ocultas"
    override val showHiddenDesc = "Redes que não divulgam o nome"
    override val showLess = "Mostrar menos"
    override val showVendor = "Mostrar o fabricante"
    override val showVendorDesc = "Exibe o rótulo do fabricante nos cartões de rede"
    override val signalHistory = "Histórico do sinal"
    override val signalUnit = "Potência do sinal"
    override val sortBandAsc = "Banda"
    override val sortBy = "Ordenar por"
    override val sortChannelAsc = "Canal"
    override val sortNameAsc = "Nome (A a Z)"
    override val sortSignalAsc = "Sinal mais fraco primeiro"
    override val sortSignalDesc = "Sinal mais forte primeiro"
    override val speedUnit = "Velocidade"
    override val startTest = "Iniciar teste"
    override val statAvg = "Média"
    override val statMax = "Máximo"
    override val statMin = "Mínimo"
    override val statSeen = "Presença nas varreduras"
    override val statStd = "Desvio padrão"
    override val statsTitle = "Estatísticas do sinal"
    override val stopTest = "Parar"
    override val strength = "Potência"
    override val tagline = "Analisador Wi-Fi moderno"
    override val tapToSetUrl = "Toque para digitar um endereço"
    override val testDuration = "Duração do teste"
    override val testDurationDesc = "Por fase (download, upload)"
    override val testFailed = "Falha no teste"
    override val testServer = "Servidor de teste"
    override val testServerDesc = "Onde a velocidade é medida"
    override val theme = "Tema"
    override val themeDesc = "Claro, escuro ou conforme o sistema"
    override val thisAp = "Este ponto de acesso"
    override val totalTime = "Duração total"
    override val tryAnotherServer = "Tente outro servidor nos ajustes."
    override val undo = "Desfazer"
    override val unknown = "Desconhecido"
    override val upload = "Upload"
    override val uploadUnsupported = "Este servidor não permite testar o upload."
    override val uploadUrlLabel = "Endereço de upload (opcional)"
    override val usage4k = "Streaming 4K"
    override val usageBrowse = "Navegação na web"
    override val usageCalls = "Chamadas de vídeo"
    override val usageGaming = "Jogos online"
    override val usageHd = "Vídeo HD"
    override val usageTitle = "O que sua conexão permite"
    override val vendor = "Fabricante"
    override val viewAllHistory = "Ver tudo"
    override val viewAvailable = "Países"
    override val viewGraph = "Gráfico"
    override val viewRating = "Avaliação"
    override val viewTable = "Tabela"
    override val viewTime = "Tempo"
    override val warning = "Atenção"
    override val width = "Largura"
    override val wifiStandard = "Padrão Wi-Fi"
    override val wps = "WPS"
    override val yes = "Sim"

    override fun strongest(
        ssid: String,
        signal: String,
    ) = "Mais forte: $ssid ($signal)"

    override fun txRx(
        tx: Int,
        rx: Int,
    ) = "$tx envio / $rx recepção Mb/s"

    override fun selectedInfo(
        ssid: String,
        dbm: Int,
        ch: Int,
        width: Int,
    ) = "$ssid - $dbm dBm - canal $ch - $width MHz"

    override fun channelN(ch: Int) = "Can. $ch"

    override fun apCount(n: Int) = "$n PA"

    override fun hmReady(acc: Int) =
        "Precisão do GPS: +/- $acc m. Toque em Gravar e ande, ou toque para adicionar pontos."

    override fun uploadFailed(reason: String) = "Falha no upload: $reason"

    override fun samples(n: Int) = "$n medições"

    override fun seconds(n: Int) = "$n segundos"

    override fun importDoneBody(n: Int) = "$n valores restaurados."

    override fun bestChannel(
        ch: Int,
        aps: Int,
        score: Float,
    ) = "Melhor canal: $ch ($aps PA, nota ${score.r1()})"

    override fun measurements(n: Int) = if (n <= 1) "medição" else "medições"

    override fun savedCount(n: Int) = if (n <= 1) "$n salva" else "$n salvas"

    override fun refreshValue(sec: Int) =
        when {
            sec <= 0 -> "Instantâneo"
            sec < 60 -> "$sec s"
            sec % 60 == 0 -> "${sec / 60} min"
            else -> "${sec / 60} min ${sec % 60} s"
        }

    override fun dataSize(bytes: Long) =
        if (bytes >=
            1_000_000_000L
        ) {
            "${(bytes / 1e8).toFloat().div(10f).r1().replace('.', ',')} GB"
        } else {
            "${(bytes / 1e6).toFloat().r1().replace('.', ',')} MB"
        }

    override fun insightTitle(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "Rede aberta: ${i.a}"
            InsightKind.WEAK_SECURITY -> "Segurança fraca: ${i.a}"
            InsightKind.WEAK_CONNECTION -> "Conexão fraca"
            InsightKind.CROWDED -> "Canal congestionado"
            InsightKind.OVERLAP -> "Canal com sobreposição"
            InsightKind.HIDDEN -> "Redes ocultas"
            InsightKind.MULTIBAND -> "Redes multibanda"
        }

    override fun insightDetail(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "Sem criptografia: outras pessoas podem ler o tráfego."
            InsightKind.WEAK_SECURITY -> "Usa ${i.b}. Recomenda-se WPA2 ou WPA3."
            InsightKind.WEAK_CONNECTION -> "Seu sinal é de ${i.n} dBm. Aproxime-se do roteador."
            InsightKind.CROWDED -> "Mais ${i.n} redes usam o canal ${i.a}. Experimente a aba Canais."
            InsightKind.OVERLAP -> "O canal ${i.a} se sobrepõe aos vizinhos. Os canais 1, 6 e 11 não se sobrepõem."
            InsightKind.HIDDEN -> "${i.n} redes não divulgam o nome."
            InsightKind.MULTIBAND -> "${i.n} redes estão disponíveis em várias bandas."
        }

    override fun tab(t: Tab) =
        when (t) {
            Tab.Networks -> "Redes"
            Tab.Channels -> "Canais"
            Tab.Heatmap -> "Mapa"
            Tab.Speed -> "Velocidade"
            Tab.Settings -> "Ajustes"
            else -> EnStrings.tab(t)
        }

    override fun deviceSection(k: DeviceSectionKind) =
        when (k) {
            DeviceSectionKind.SYSTEM -> "Sistema"
            DeviceSectionKind.PROCESSOR -> "Processador"
            DeviceSectionKind.GRAPHICS -> "Gráficos"
            DeviceSectionKind.MEMORY -> "Memória"
            DeviceSectionKind.STORAGE -> "Armazenamento"
            DeviceSectionKind.DISPLAY -> "Tela"
            DeviceSectionKind.BATTERY -> "Bateria"
            DeviceSectionKind.NETWORK -> "Recursos Wi-Fi"
            else -> EnStrings.deviceSection(k)
        }

    override fun deviceField(f: DeviceField) =
        when (f) {
            DeviceField.DEVICE -> "Dispositivo"
            DeviceField.MANUFACTURER -> "Fabricante"
            DeviceField.MODEL -> "Modelo"
            DeviceField.OS -> "Sistema operacional"
            DeviceField.OS_VERSION -> "Versão"
            DeviceField.ARCHITECTURE -> "Arquitetura"
            DeviceField.KERNEL -> "Kernel"
            DeviceField.HOSTNAME -> "Nome do computador"
            DeviceField.SECURITY_PATCH -> "Patch de segurança"
            DeviceField.BOARD -> "Placa-mãe"
            DeviceField.BIOS -> "BIOS / firmware"
            DeviceField.CPU -> "Processador"
            DeviceField.CORES -> "Núcleos"
            DeviceField.THREADS -> "Threads"
            DeviceField.MAX_FREQ -> "Frequência máx."
            DeviceField.SOC -> "Chip"
            DeviceField.GPU -> "Placa de vídeo"
            DeviceField.DRIVER -> "Driver"
            DeviceField.RAM_TOTAL -> "RAM total"
            DeviceField.RAM_FREE -> "RAM disponível"
            DeviceField.RESOLUTION -> "Resolução"
            DeviceField.REFRESH_RATE -> "Taxa de atualização"
            DeviceField.DENSITY -> "Densidade"
            DeviceField.BATTERY_LEVEL -> "Nível"
            DeviceField.BATTERY_STATE -> "Estado"
            DeviceField.BATTERY_TEMP -> "Temperatura"
            DeviceField.BATTERY_TECH -> "Tecnologia"
            DeviceField.WIFI_STANDARDS -> "Padrões compatíveis"
            DeviceField.WIFI_BANDS -> "Bandas compatíveis"
            DeviceField.WIFI_CURRENT -> "Conexão atual"
            DeviceField.WIFI_LINK -> "Velocidade do enlace"
            DeviceField.WIFI_FEATURES -> "Recursos Wi-Fi"
            DeviceField.CELLULAR -> "Celular (4G/5G)"
            else -> EnStrings.deviceField(f)
        }

    override fun adapterType(a: AdapterType) =
        when (a) {
            AdapterType.ETHERNET -> "Ethernet"
            AdapterType.WIFI -> "Wi-Fi"
            AdapterType.CELLULAR -> "Celular"
            AdapterType.BLUETOOTH -> "Bluetooth"
            AdapterType.OTHER -> "Outro"
            else -> EnStrings.adapterType(a)
        }

    override fun themeModeLabel(m: ThemeMode) =
        when (m) {
            ThemeMode.SYSTEM -> "Padrão do sistema"
            ThemeMode.LIGHT -> "Claro"
            ThemeMode.DARK -> "Escuro"
            else -> EnStrings.themeModeLabel(m)
        }

    override fun paletteLabel(p: ThemePaletteStyle) =
        when (p) {
            ThemePaletteStyle.TONAL_SPOT -> "Tom tonal"
            ThemePaletteStyle.VIBRANT -> "Vibrante"
            ThemePaletteStyle.EXPRESSIVE -> "Expressivo"
            ThemePaletteStyle.RAINBOW -> "Arco-íris"
            ThemePaletteStyle.FRUIT_SALAD -> "Salada de frutas"
            ThemePaletteStyle.MONOCHROME -> "Monocromático"
            ThemePaletteStyle.NEUTRAL -> "Neutro"
            ThemePaletteStyle.CONTENT -> "Conteúdo"
            else -> EnStrings.paletteLabel(p)
        }

    override fun signalUnitLabel(u: SignalUnit) =
        when (u) {
            SignalUnit.DBM -> "dBm"
            SignalUnit.PERCENT -> "Porcentagem"
            else -> EnStrings.signalUnitLabel(u)
        }

    override fun distanceUnitLabel(u: DistanceUnit) =
        when (u) {
            DistanceUnit.METERS -> "Metros"
            DistanceUnit.FEET -> "Pés"
            else -> EnStrings.distanceUnitLabel(u)
        }

    override fun speedUnitLabel(u: SpeedUnit) =
        when (u) {
            SpeedUnit.MBPS -> "Megabits por segundo (Mb/s)"
            SpeedUnit.MBYTES -> "Megabytes por segundo (MB/s)"
            else -> EnStrings.speedUnitLabel(u)
        }

    override fun fontLabel(f: FontOption) = if (f == FontOption.SYSTEM) "Fonte do sistema" else f.label

    override fun deviceValue(v: String) =
        when (v) {
            "Charging" -> "Carregando"
            "Discharging" -> "Na bateria"
            "Full" -> "Cheia"
            "Not charging" -> "Não está carregando"
            "Supported" -> "Compatível"
            "Not supported" -> "Não compatível"
            else -> v
        }

    override fun country(s: String) =
        when (s) {
            "Global network" -> "Rede global"
            "Germany" -> "Alemanha"
            "Sweden" -> "Suécia"
            "Your own URL" -> "Seu próprio endereço"
            else -> s
        }

    override fun countryName(c: Country) = localizedCountryName(c, "pt")

    override fun languageLabel(l: AppLanguage) =
        when (l) {
            AppLanguage.SYSTEM -> "Padrão do sistema"
            else -> l.nativeName()
        }
}
