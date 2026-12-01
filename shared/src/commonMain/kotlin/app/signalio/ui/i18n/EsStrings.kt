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

/** Spanish strings. Any member not overridden here falls back to English. */
object EsStrings : Strings by EnStrings {
    override val accentColor = "Color de acento"
    override val accentDesc = "Se usa si los colores del sistema están desactivados o no disponibles"
    override val adapterConnected = "Conectado"
    override val adapterDisconnected = "Desconectado"
    override val alertBelow = "Conexión por debajo de tu umbral de alerta"
    override val alertThreshold = "Umbral de alerta"
    override val alertsDesc = "Avisar cuando la conexión baje de un umbral"
    override val alertsTitle = "Alerta de señal"
    override val all = "Todos"
    override val apsSameName = "Puntos de acceso con este nombre"
    override val authentication = "Autenticación"
    override val avgSpeed = "media"
    override val back = "Atrás"
    override val backupDesc = ""
    override val backupTitle = "Copia de seguridad"
    override val band = "Banda"
    override val bandsUsed = "Bandas utilizadas"
    override val bestAlternative = "Alternativa"
    override val bssid = "BSSID"
    override val cancel = "Cancelar"
    override val catAboutDesc = "Versión, licencias, créditos, restablecimiento"
    override val catAppearanceDesc = "Tema, colores, fuente, idioma, animaciones"
    override val catDataDesc = "Favoritos y datos guardados"
    override val catDeviceDesc = "Componentes, sistema y adaptadores de red de este dispositivo"
    override val catScanningDesc = "Frecuencia de actualización, historial, banda por defecto"
    override val catSpeedDesc = "Servidor, duración, historial"
    override val catUnitsDesc = "Unidades de señal, distancia y velocidad"
    override val centerFreq = "Frecuencia central"
    override val change = "Cambiar"
    override val channel = "Canal"
    override val channelShort = "can."
    override val clearAction = "Borrar"
    override val clearFavBody = "Se eliminarán todas las redes favoritas."
    override val clearFavTitle = "¿Borrar los favoritos?"
    override val clearHistory = "Borrar el historial"
    override val clearSpeedBody = "Se eliminarán todos los resultados de las pruebas de velocidad."
    override val clearSpeedHistory = "Historial de pruebas de velocidad"
    override val clearSpeedHistoryDesc = "Eliminar todos los resultados guardados"
    override val clearSpeedTitle = "¿Borrar el historial?"
    override val close = "Cerrar"
    override val compactCards = "Tarjetas de red compactas"
    override val compactCardsDesc = "Oculta la barra de señal y las etiquetas de las tarjetas de red"
    override val connectedPill = "Conectado"
    override val connectionAtTest = "Conexión durante la prueba"
    override val connectionTitle = "Conexión"
    override val copied = "Copiado"
    override val countryDesc = "Determina los canales Wi-Fi permitidos donde estás"
    override val countryNote = "Datos orientativos de WiFiAnalyzer. La normativa cambia: consulta a tu autoridad local."
    override val countryTitle = "País / región"
    override val credits = "Créditos"
    override val creditsDesc = "Ideas del mapa de calor: wifi-heatmapper y WaveScope (MIT). Fuentes: Inter, Maple Mono (OFL)."
    override val customServer = "Servidor personalizado"
    override val dataAttribution = "Datos e imágenes del mapa"
    override val dataUsed = "datos usados"
    override val dateLabel = "Fecha"
    override val defaultBand = "Banda por defecto"
    override val defaultBandDesc = "La usan el gráfico y la evaluación de canales"
    override val defaultMap = "Fondo del mapa de calor"
    override val defaultMapDesc = "Mapa que se muestra detrás del mapa de calor"
    override val deleteEntry = "Eliminar esta prueba"
    override val deviceLoading = "Leyendo el hardware…"
    override val deviceRefresh = "Actualizar"
    override val deviceShare = "Copiar o compartir"
    override val deviceUnavailable = "La información de hardware no está disponible en este dispositivo."
    override val distanceDesc = "Distancia estimada hasta los puntos de acceso"
    override val distanceUnit = "Distancia"
    override val dns = "DNS"
    override val done = "Terminado"
    override val download = "Descarga"
    override val downloadUrlLabel = "Dirección de descarga (un archivo grande)"
    override val dynamicColor = "Colores del sistema"
    override val dynamicColorDesc = "Colores de tu fondo de pantalla (Android) o del color de énfasis del sistema (Windows, macOS, Linux)"
    override val encryption = "Cifrado"
    override val estDistance = "Distancia estimada"
    override val exportBackup = "Exportar los ajustes"
    override val exportBackupDesc = "Guardar ajustes y favoritos en un archivo"
    override val exportHistory = "Exportar el historial"
    override val exportMenu = "Compartir y exportar"
    override val exportPoints = "Exportar mediciones (CSV)"
    override val favoriteNetworks = "Redes favoritas"
    override val favorites = "Favoritos"
    override val filterSecurity = "Seguridad"
    override val filterStrength = "Señal mín."
    override val font = "Fuente"
    override val fontDesc = "Fuente usada en toda la aplicación"
    override val freqRange = "Rango de frecuencias"
    override val frequency = "Frecuencia"
    override val gateway = "Puerta de enlace"
    override val hiddenNetwork = "(red oculta)"
    override val hintTapCurve = "Toca una curva o un nombre para resaltar una red"
    override val historyEmpty = "Tus resultados aparecerán aquí."
    override val historyLength = "Longitud del historial"
    override val historyLengthDesc = "Mediciones conservadas para el gráfico temporal"
    override val historyTitle = "Historial"
    override val hmAps = "Puntos de acceso"
    override val hmBestAp = "Mejor AP"
    override val hmChangePlan = "Cambiar plano"
    override val hmExportCsvAll = "Exportar mediciones (CSV, todos los AP)"
    override val hmExportProject = "Guardar el proyecto (JSON)"
    override val hmExportSvg = "Exportar el mapa (SVG)"
    override val hmGpsOff = "La ubicación está desactivada o denegada. Toca el plano para colocar las mediciones a mano."
    override val hmHint = "Pellizca o desplázate para hacer zoom, arrastra para mover."
    override val hmMetricAvg = "Media"
    override val hmMetricCov = "Cubierto"
    override val hmMetricMax = "Más fuerte"
    override val hmMetricMin = "Más débil"
    override val hmNoGps = "Toca el plano para colocar mediciones (este dispositivo no tiene GPS)."
    override val hmNoReadings = "Aún no se ha detectado ningún punto de acceso."
    override val hmOpacity = "Opacidad"
    override val hmOpenProject = "Abrir un proyecto"
    override val hmPlan = "Plano de planta"
    override val hmPlanInvalid = "No se pudo leer esta imagen."
    override val hmPlanWidth = "Ancho del plano"
    override val hmPlanWidthDesc = "Ancho real del plano en metros, para distancias y escala exactas."
    override val hmProjectInvalid = "Este archivo no es un proyecto de mapa de calor de Signalio válido."
    override val hmRemovePlan = "Quitar plano"
    override val hmShareSummary = "Compartir el resumen"
    override val hmTapToMeasure = "Toca el plano donde estés para medir. Mantén pulsado un punto para eliminarlo."
    override val hmThreshold = "Umbral de cobertura"
    override val hmViewCoverage = "Cobertura"
    override val hmViewSignal = "Señal"
    override val hmWaiting = "Esperando al GPS. Funciona mejor al aire libre o en espacios amplios y despejados."
    override val hmZoomReset = "Recentrar la vista"
    override val importBackup = "Importar los ajustes"
    override val importBackupDesc = "Restaurar desde una copia de Signalio"
    override val importDoneTitle = "Ajustes restaurados"
    override val importFailBody = "Este archivo no es una copia de Signalio válida."
    override val importFailTitle = "Error al importar"
    override val includeHistory = "Incluir el historial de pruebas"
    override val includeHistoryDesc = "Añadir las pruebas de velocidad pasadas a la copia"
    override val infoAlertThreshold = "Se compara con el RSSI (potencia de la señal recibida) de la red a la que estás conectado, en dBm. Alrededor de −50 dBm es excelente; −67 dBm es el mínimo habitual para videollamadas y streaming; por debajo de −80 dBm la conexión es poco fiable."
    override val infoAuth = "Forma en que los dispositivos demuestran su identidad: PSK es una contraseña compartida, SAE es el intercambio de contraseña de WPA3 (protegido contra intentos sin conexión), EAP / 802.1X usa cuentas individuales (redes de empresa)."
    override val infoCenterFreq = "Punto medio del rango de frecuencias que usa la red. Con canales de 40 MHz o más, difiere de la frecuencia del canal principal."
    override val infoChannel = "Un canal es una franja numerada de una banda, con frecuencia fija: el canal 6 está en 2437 MHz, el canal 36 en 5180 MHz. Las redes vecinas deberían usar canales distintos."
    override val infoCountry = "El dominio regulatorio define qué canales y qué potencias máximas de emisión están permitidos. Signalio solo lo usa para filtrar los canales que sugiere; no modifica ningún ajuste de tu tarjeta Wi-Fi ni de tu router. Los datos son orientativos: consulta las normas de tu regulador local."
    override val infoDefaultBand = "Banda que se muestra primero en el gráfico y la evaluación de canales.\n2,4 GHz: mayor alcance, pero muy saturada.\n5 GHz: más rápida, menor alcance.\n6 GHz: Wi-Fi 6E / 7, la menos saturada; requiere hardware compatible."
    override val infoDistance = "Estimada a partir de la señal y la frecuencia con el modelo de pérdida en espacio libre. Las paredes, los muebles y la orientación de la antena cambian mucho el resultado: tómala como un orden de magnitud, no como una medida."
    override val infoDynamicColor = "Android 12 y posteriores: los colores siguen tu fondo de pantalla (Material You).\nWindows, macOS, GNOME y KDE: los colores siguen el color de énfasis del sistema. Se lee al iniciar y cada vez que la ventana recupera el foco, así que un cambio en los ajustes del sistema se aplica al volver a la app.\n\nSi el color del sistema no se puede leer (por ejemplo, en otros escritorios Linux), se usa el color de acento elegido más abajo."
    override val infoEncryption = "Cifrado que protege el tráfico: CCMP (AES) es la opción estándar y segura, GCMP lo usan WPA3 y los estándares recientes, TKIP está obsoleto."
    override val infoFreqRange = "Espectro que usa la red: frecuencia central ± la mitad del ancho. Dos redes se molestan cuando sus rangos se solapan."
    override val infoHistory = "Número de escaneos que se guardan en memoria para el gráfico temporal y las estadísticas de la señal. El tiempo cubierto depende de la frecuencia de actualización: 120 mediciones a 1 s son 2 minutos; a 5 s son 10 minutos."
    override val infoOnChannel = "Otros puntos de acceso en el mismo canal. Se reparten el tiempo de emisión: solo un dispositivo puede hablar a la vez, lo que reduce la velocidad de todos."
    override val infoOverlap = "Puntos de acceso en canales cercanos. En 2,4 GHz los canales están separados 5 MHz pero miden 20 MHz de ancho: dos canales a menos de 5 de distancia se solapan en parte (solo 1, 6 y 11 están totalmente separados). Un solapamiento parcial crea interferencias, peores que compartir el mismo canal. En 5 y 6 GHz, los canales de 20 MHz no se solapan."
    override val infoPauseBg = "En ordenador no se escanea nada mientras la ventana está minimizada: no se lanza ningún comando del sistema y la radio queda en reposo. En Android no se escanea nada cuando la app sale de la pantalla. El escaneo se reanuda en cuanto vuelves.\n\nDesactiva esta opción para seguir grabando con la ventana minimizada. De todos modos, Android limita mucho los escaneos en segundo plano: obtendrás muy pocos resultados."
    override val infoQuality = "Valoración basada solo en el RSSI: excelente desde −55 dBm, buena desde −66, media desde −77, débil desde −88, muy débil por debajo. La calidad real también depende del ruido y las interferencias, que la mayoría de las tarjetas no informan."
    override val infoRefresh = "En cada actualización, la app pide al adaptador Wi-Fi la lista de redes cercanas. «Instantáneo» lanza un nuevo escaneo en cuanto termina el anterior (4 por segundo como máximo): el límite real lo impone el sistema, no la app.\n\nAndroid: una app en primer plano puede lanzar unos 4 escaneos cada 2 minutos. Las peticiones más rápidas se ignoran y la app solo recibe los resultados que el sistema ya conoce. En Android 10 y posteriores, Opciones de desarrollador › Limitación de escaneo Wi-Fi elimina esta restricción.\n\nWindows: el sistema solo actualiza su lista de redes de forma periódica (normalmente cada pocos segundos), así que actualizar más rápido devuelve sobre todo los mismos datos.\n\nLinux (NetworkManager): cada actualización fuerza un nuevo escaneo de radio, lo que puede perturbar brevemente la conexión.\n\nUna frecuencia alta ocupa de forma permanente el procesador y la radio Wi-Fi. Para sesiones largas, 5 segundos o más es un buen compromiso."
    override val infoSecurity = "Protección anunciada por el punto de acceso. WPA3 (SAE) es la más segura, WPA2 con AES sigue siendo correcta, WPA y WEP están rotos, y «Abierta» significa sin cifrado. La cadena de capacidades en bruto que da la tarjeta se muestra bajo el nombre."
    override val infoStandard = "Generación IEEE 802.11: 802.11n corresponde a Wi-Fi 4, ac a Wi-Fi 5, ax a Wi-Fi 6 / 6E y be a Wi-Fi 7. Las generaciones recientes son más rápidas y gestionan mejor los lugares saturados, pero tu dispositivo también debe ser compatible."
    override val infoStd = "Desviación estándar de la señal en el historial grabado. Un valor bajo (menos de 3 dB) indica un enlace estable; un valor alto revela movimiento, interferencias o una señal al límite."
    override val infoStrength = "RSSI (Received Signal Strength Indicator) en dBm: una escala logarítmica de potencia siempre negativa; cuanto más cerca de 0, más fuerte es la señal. Cada pérdida de 3 dB reduce a la mitad la potencia recibida.\n\nEl porcentaje es 2 × (dBm + 100), limitado a 0–100 %. Es una aproximación sencilla: cada fabricante usa su propia escala.\n\nEn Windows, el sistema solo da un porcentaje de calidad, que Signalio convierte a dBm con calidad / 2 − 100. Este valor es aproximado."
    override val infoVendor = "Deducido de los 3 primeros bytes del BSSID (OUI), asignados por el IEEE a los fabricantes de chips y dispositivos. Indica el fabricante de la radio, no siempre la marca de la caja. Las direcciones privadas (aleatorias) no tienen fabricante."
    override val infoWidth = "Ancho del canal: 20, 40, 80 o 160 MHz. Un canal más ancho es más rápido pero ocupa más espectro: se solapa más y soporta peor las interferencias. En 2,4 GHz, 20 MHz suele ser la mejor opción."
    override val infoWps = "WPS (Wi-Fi Protected Setup) permite asociar un dispositivo con un botón o un PIN. El método por PIN tiene fallos conocidos: se recomienda desactivar WPS en el router."
    override val insightsTitle = "Diagnóstico"
    override val ipAddress = "Dirección IP"
    override val jitter = "Jitter"
    override val language = "Idioma"
    override val languageDesc = "Idioma de la aplicación"
    override val lastSeen = "Última señal"
    override val license = "Licencia"
    override val licenseDesc = "GPL-3.0 o posterior. Basado en WiFiAnalyzer y Metrolist."
    override val licenseNoteMetrolist = "Los archivos derivados de Metrolist están bajo GPL-3.0: por tanto, Signalio se distribuye en conjunto bajo GPL-3.0."
    override val licensesDesc = "Proyectos, bibliotecas, fuentes y datos que usa Signalio"
    override val licensesIntro = "Signalio es software libre. Se apoya en los trabajos de código abierto de abajo; cada proyecto conserva su propia licencia."
    override val licensesTitle = "Licencias de código abierto"
    override val linkSpeed = "Velocidad de enlace"
    override val liveSpeed = "Velocidad en directo"
    override val macInfoBody = "Desde Android 10, el sistema oculta a las aplicaciones la dirección MAC del hardware, y ningún permiso permite desbloquearla. Android también usa una dirección MAC privada distinta para cada red Wi-Fi. Puedes ver la de una red en Ajustes › Wi-Fi › tu red › Avanzado › Privacidad / tipo de dirección MAC."
    override val macInfoTitle = "¿Por qué se oculta la dirección MAC?"
    override val macUnavailable = "Dirección MAC oculta por Android"
    override val mapOff = "Sin mapa"
    override val mapPlan = "Plano"
    override val mapSatellite = "Satélite"
    override val mapWaitingFix = "El mapa aparece en cuanto hay una posición GPS disponible."
    override val markHere = "Marcar aquí"
    override val measuringLatency = "Midiendo la latencia..."
    override val nameUnavailable = "Nombre no disponible (se requiere permiso de ubicación)"
    override val netCountLabel = "redes"
    override val networkAdapters = "Adaptadores de red"
    override val networkName = "Red"
    override val networksNearby = "redes cercanas"
    override val no = "No"
    override val noChannelsAllowed = "Ningún canal permitido"
    override val noEthernet = "No se ha detectado ningún adaptador Ethernet"
    override val noMatch = "Ninguna red coincide con este filtro."
    override val noNetworksBand = "Ninguna red en esta banda"
    override val noSearchResult = "Ninguna red coincide con tu búsqueda"
    override val notConnected = "Sin conexión Wi-Fi"
    override val notConnectedHint = "Conéctate a una red para ver sus detalles aquí."
    override val onThisChannel = "Redes en este canal"
    override val openSourceLibs = "Bibliotecas"
    override val overlapping = "Redes que se solapan"
    override val paletteStyle = "Estilo de paleta"
    override val paletteStyleDesc = "Forma de generar los colores a partir del acento"
    override val pause = "Pausa"
    override val pauseBackground = "Pausar cuando no está visible"
    override val pauseBackgroundDesc = "Detiene el escaneo mientras la app está minimizada o en segundo plano"
    override val peakSpeed = "pico"
    override val ping = "Ping"
    override val pingAvg = "Ping - medio"
    override val pingMax = "Ping - máximo"
    override val pingMin = "Ping - mínimo"
    override val previewBody = "Tus colores, formas y fuente"
    override val previewTitle = "Vista previa"
    override val protocol = "Protocolo"
    override val publicIp = "Tu IP pública"
    override val pureBlack = "Negro puro"
    override val pureBlackDesc = "Fondo negro profundo en modo oscuro"
    override val qExcellent = "Excelente"
    override val qFair = "Media"
    override val qGood = "Buena"
    override val qVeryWeak = "Muy débil"
    override val qWeak = "Débil"
    override val quality = "Calidad"
    override val ratingExcellent = "Excelente"
    override val ratingFair = "Media"
    override val ratingGood = "Buena"
    override val ratingPoor = "Baja"
    override val ready = "Listo"
    override val recommended = "Recomendado"
    override val record = "Grabar"
    override val reduceMotion = "Reducir animaciones"
    override val reduceMotionDesc = "Animaciones más suaves y cortas"
    override val refreshHeavy = "Una actualización rápida consume más batería y procesador"
    override val refreshInstant = "Instantáneo"
    override val reportTitle = "Informe Wi-Fi"
    override val resetAction = "Restablecer"
    override val resetBody = "Todos los ajustes volverán a sus valores por defecto."
    override val resetSettings = "Restablecer los ajustes"
    override val resetSettingsDesc = "Volver a todos los valores por defecto"
    override val resetTitle = "¿Restablecer los ajustes?"
    override val resultTitle = "Resultado"
    override val save = "Guardar"
    override val saveCsv = "Guardar como CSV"
    override val saveFile = "Guardar en un archivo"
    override val saveJson = "Guardar como JSON"
    override val savePdf = "Guardar informe PDF"
    override val saveSpeedHistory = "Guardar el historial de pruebas"
    override val saveSpeedHistoryDesc = "Conserva los últimos resultados en la pestaña Velocidad"
    override val scanInterval = "Frecuencia de actualización"
    override val scanIntervalDesc = "Con qué frecuencia se vuelven a escanear las redes cercanas"
    override val searchNetworks = "Buscar una red"
    override val secAbout = "Acerca de"
    override val secAccessPoints = "Puntos de acceso"
    override val secAppearance = "Apariencia"
    override val secBands = "Bandas utilizadas"
    override val secChannel = "Canal"
    override val secColors = "Colores"
    override val secData = "Datos"
    override val secDevice = "Mi dispositivo"
    override val secLook = "Estilo y animaciones"
    override val secNetwork = "Red"
    override val secScanning = "Escaneo"
    override val secSecurityDetails = "Detalles de seguridad"
    override val secSignal = "Señal"
    override val secSpeed = "Prueba de velocidad"
    override val secSpeedDetails = "Detalles"
    override val secUnits = "Unidades"
    override val security = "Seguridad"
    override val selectNetwork = "Selecciona una red para ver sus detalles"
    override val server = "Servidor"
    override val serverHost = "Host del servidor"
    override val serverLocation = "Ubicación del servidor"
    override val sessionClear = "Borrar la sesión"
    override val sessionExport = "Exportar la sesión"
    override val sessionRecord = "Grabar una sesión"
    override val sessionScans = "escaneos"
    override val sessionStop = "Detener la grabación"
    override val shareCsv = "Compartir como CSV"
    override val shareJson = "Compartir como JSON"
    override val shareText = "Compartir como texto"
    override val showHidden = "Mostrar redes ocultas"
    override val showHiddenDesc = "Redes que no difunden su nombre"
    override val showLess = "Mostrar menos"
    override val showVendor = "Mostrar el fabricante"
    override val showVendorDesc = "Muestra la etiqueta del fabricante en las tarjetas de red"
    override val signalHistory = "Historial de la señal"
    override val signalUnit = "Potencia de la señal"
    override val sortBandAsc = "Banda"
    override val sortBy = "Ordenar por"
    override val sortChannelAsc = "Canal"
    override val sortNameAsc = "Nombre (A a Z)"
    override val sortSignalAsc = "Señal más débil primero"
    override val sortSignalDesc = "Señal más fuerte primero"
    override val speedUnit = "Velocidad"
    override val startTest = "Iniciar prueba"
    override val statAvg = "Media"
    override val statMax = "Máximo"
    override val statMin = "Mínimo"
    override val statSeen = "Presencia en los escaneos"
    override val statStd = "Desv. estándar"
    override val statsTitle = "Estadísticas de la señal"
    override val stopTest = "Detener"
    override val strength = "Potencia"
    override val tagline = "Analizador Wi-Fi moderno"
    override val tapToSetUrl = "Toca para introducir una dirección"
    override val testDuration = "Duración de la prueba"
    override val testDurationDesc = "Por fase (descarga, subida)"
    override val testFailed = "La prueba ha fallado"
    override val testServer = "Servidor de prueba"
    override val testServerDesc = "Dónde se mide la velocidad"
    override val theme = "Tema"
    override val themeDesc = "Claro, oscuro o según el sistema"
    override val thisAp = "Este punto de acceso"
    override val totalTime = "Duración total"
    override val tryAnotherServer = "Prueba otro servidor en los ajustes."
    override val undo = "Deshacer"
    override val unknown = "Desconocido"
    override val upload = "Subida"
    override val uploadUnsupported = "Este servidor no permite probar la subida."
    override val uploadUrlLabel = "Dirección de subida (opcional)"
    override val usage4k = "Streaming 4K"
    override val usageBrowse = "Navegación web"
    override val usageCalls = "Videollamadas"
    override val usageGaming = "Juegos en línea"
    override val usageHd = "Vídeo HD"
    override val usageTitle = "Lo que permite tu conexión"
    override val vendor = "Fabricante"
    override val viewAllHistory = "Ver todo"
    override val viewAvailable = "Países"
    override val viewGraph = "Gráfico"
    override val viewRating = "Evaluación"
    override val viewTable = "Tabla"
    override val viewTime = "Tiempo"
    override val warning = "Atención"
    override val width = "Ancho"
    override val wifiStandard = "Estándar Wi-Fi"
    override val wps = "WPS"
    override val yes = "Sí"

    override fun strongest(
        ssid: String,
        signal: String,
    ) = "La más fuerte: $ssid ($signal)"

    override fun txRx(
        tx: Int,
        rx: Int,
    ) = "$tx envío / $rx recepción Mb/s"

    override fun selectedInfo(
        ssid: String,
        dbm: Int,
        ch: Int,
        width: Int,
    ) = "$ssid - $dbm dBm - canal $ch - $width MHz"

    override fun channelN(ch: Int) = "Can. $ch"

    override fun apCount(n: Int) = "$n PA"

    override fun hmReady(acc: Int) = "Precisión GPS: +/- $acc m. Pulsa Grabar y camina, o toca para añadir puntos."

    override fun uploadFailed(reason: String) = "Fallo en la subida: $reason"

    override fun samples(n: Int) = "$n mediciones"

    override fun seconds(n: Int) = "$n segundos"

    override fun importDoneBody(n: Int) = "$n valores restaurados."

    override fun bestChannel(
        ch: Int,
        aps: Int,
        score: Float,
    ) = "Mejor canal: $ch ($aps PA, nota ${score.r1()})"

    override fun measurements(n: Int) = if (n <= 1) "medición" else "mediciones"

    override fun savedCount(n: Int) = if (n <= 1) "$n guardada" else "$n guardadas"

    override fun refreshValue(sec: Int) =
        when {
            sec <= 0 -> "Instantáneo"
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
            InsightKind.OPEN -> "Red abierta: ${i.a}"
            InsightKind.WEAK_SECURITY -> "Seguridad débil: ${i.a}"
            InsightKind.WEAK_CONNECTION -> "Conexión débil"
            InsightKind.CROWDED -> "Canal saturado"
            InsightKind.OVERLAP -> "Canal con solapamiento"
            InsightKind.HIDDEN -> "Redes ocultas"
            InsightKind.MULTIBAND -> "Redes multibanda"
        }

    override fun insightDetail(i: Insight) =
        when (i.kind) {
            InsightKind.OPEN -> "Sin cifrado: otras personas pueden leer el tráfico."
            InsightKind.WEAK_SECURITY -> "Usa ${i.b}. Se recomienda WPA2 o WPA3."
            InsightKind.WEAK_CONNECTION -> "Tu señal es de ${i.n} dBm. Acércate al router."
            InsightKind.CROWDED -> "${i.n} redes más usan el canal ${i.a}. Prueba la pestaña Canales."
            InsightKind.OVERLAP -> "El canal ${i.a} se solapa con sus vecinos. Los canales 1, 6 y 11 no lo hacen."
            InsightKind.HIDDEN -> "${i.n} redes no difunden su nombre."
            InsightKind.MULTIBAND -> "${i.n} redes están disponibles en varias bandas."
        }

    override fun tab(t: Tab) =
        when (t) {
            Tab.Networks -> "Redes"
            Tab.Channels -> "Canales"
            Tab.Heatmap -> "Mapa"
            Tab.Speed -> "Velocidad"
            Tab.Settings -> "Ajustes"
            else -> EnStrings.tab(t)
        }

    override fun deviceSection(k: DeviceSectionKind) =
        when (k) {
            DeviceSectionKind.SYSTEM -> "Sistema"
            DeviceSectionKind.PROCESSOR -> "Procesador"
            DeviceSectionKind.GRAPHICS -> "Gráficos"
            DeviceSectionKind.MEMORY -> "Memoria"
            DeviceSectionKind.STORAGE -> "Almacenamiento"
            DeviceSectionKind.DISPLAY -> "Pantalla"
            DeviceSectionKind.BATTERY -> "Batería"
            DeviceSectionKind.NETWORK -> "Capacidades Wi-Fi"
            else -> EnStrings.deviceSection(k)
        }

    override fun deviceField(f: DeviceField) =
        when (f) {
            DeviceField.DEVICE -> "Dispositivo"
            DeviceField.MANUFACTURER -> "Fabricante"
            DeviceField.MODEL -> "Modelo"
            DeviceField.OS -> "Sistema operativo"
            DeviceField.OS_VERSION -> "Versión"
            DeviceField.ARCHITECTURE -> "Arquitectura"
            DeviceField.KERNEL -> "Kernel"
            DeviceField.HOSTNAME -> "Nombre del equipo"
            DeviceField.SECURITY_PATCH -> "Parche de seguridad"
            DeviceField.BOARD -> "Placa base"
            DeviceField.BIOS -> "BIOS / firmware"
            DeviceField.CPU -> "Procesador"
            DeviceField.CORES -> "Núcleos"
            DeviceField.THREADS -> "Hilos"
            DeviceField.MAX_FREQ -> "Frecuencia máx."
            DeviceField.SOC -> "Chip"
            DeviceField.GPU -> "Tarjeta gráfica"
            DeviceField.DRIVER -> "Controlador"
            DeviceField.RAM_TOTAL -> "RAM total"
            DeviceField.RAM_FREE -> "RAM disponible"
            DeviceField.RESOLUTION -> "Resolución"
            DeviceField.REFRESH_RATE -> "Frecuencia de pantalla"
            DeviceField.DENSITY -> "Densidad"
            DeviceField.BATTERY_LEVEL -> "Nivel"
            DeviceField.BATTERY_STATE -> "Estado"
            DeviceField.BATTERY_TEMP -> "Temperatura"
            DeviceField.BATTERY_TECH -> "Tecnología"
            DeviceField.WIFI_STANDARDS -> "Estándares compatibles"
            DeviceField.WIFI_BANDS -> "Bandas compatibles"
            DeviceField.WIFI_CURRENT -> "Conexión actual"
            DeviceField.WIFI_LINK -> "Velocidad de enlace"
            DeviceField.WIFI_FEATURES -> "Funciones Wi-Fi"
            DeviceField.CELLULAR -> "Móvil (4G/5G)"
            else -> EnStrings.deviceField(f)
        }

    override fun adapterType(a: AdapterType) =
        when (a) {
            AdapterType.ETHERNET -> "Ethernet"
            AdapterType.WIFI -> "Wi-Fi"
            AdapterType.CELLULAR -> "Móvil"
            AdapterType.BLUETOOTH -> "Bluetooth"
            AdapterType.OTHER -> "Otro"
            else -> EnStrings.adapterType(a)
        }

    override fun themeModeLabel(m: ThemeMode) =
        when (m) {
            ThemeMode.SYSTEM -> "Según el sistema"
            ThemeMode.LIGHT -> "Claro"
            ThemeMode.DARK -> "Oscuro"
            else -> EnStrings.themeModeLabel(m)
        }

    override fun paletteLabel(p: ThemePaletteStyle) =
        when (p) {
            ThemePaletteStyle.TONAL_SPOT -> "Tono tonal"
            ThemePaletteStyle.VIBRANT -> "Vibrante"
            ThemePaletteStyle.EXPRESSIVE -> "Expresivo"
            ThemePaletteStyle.RAINBOW -> "Arcoíris"
            ThemePaletteStyle.FRUIT_SALAD -> "Macedonia"
            ThemePaletteStyle.MONOCHROME -> "Monocromo"
            ThemePaletteStyle.NEUTRAL -> "Neutro"
            ThemePaletteStyle.CONTENT -> "Contenido"
            else -> EnStrings.paletteLabel(p)
        }

    override fun signalUnitLabel(u: SignalUnit) =
        when (u) {
            SignalUnit.DBM -> "dBm"
            SignalUnit.PERCENT -> "Porcentaje"
            else -> EnStrings.signalUnitLabel(u)
        }

    override fun distanceUnitLabel(u: DistanceUnit) =
        when (u) {
            DistanceUnit.METERS -> "Metros"
            DistanceUnit.FEET -> "Pies"
            else -> EnStrings.distanceUnitLabel(u)
        }

    override fun speedUnitLabel(u: SpeedUnit) =
        when (u) {
            SpeedUnit.MBPS -> "Megabits por segundo (Mb/s)"
            SpeedUnit.MBYTES -> "Megabytes por segundo (MB/s)"
            else -> EnStrings.speedUnitLabel(u)
        }

    override fun fontLabel(f: FontOption) = if (f == FontOption.SYSTEM) "Fuente del sistema" else f.label

    override fun deviceValue(v: String) =
        when (v) {
            "Charging" -> "Cargando"
            "Discharging" -> "Con batería"
            "Full" -> "Completa"
            "Not charging" -> "No se está cargando"
            "Supported" -> "Compatible"
            "Not supported" -> "No compatible"
            else -> v
        }

    override fun country(s: String) =
        when (s) {
            "Global network" -> "Red global"
            "Germany" -> "Alemania"
            "Sweden" -> "Suecia"
            "Your own URL" -> "Tu propia dirección"
            else -> s
        }

    override fun countryName(c: Country) = localizedCountryName(c, "es")

    override fun languageLabel(l: AppLanguage) =
        when (l) {
            AppLanguage.SYSTEM -> "Según el sistema"
            else -> l.nativeName()
        }
}
