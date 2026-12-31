package com.example.engine

import com.example.data.HardwareState
import com.example.data.LogEntry
import com.example.data.VfsNode
import com.example.data.VirtualAppId
import com.example.data.VirtualDeviceEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ShellResult(
    val output: String,
    val isError: Boolean = false,
    val newCwd: String? = null,
    val updatedVfs: Map<String, VfsNode>? = null,
    val clearScreen: Boolean = false,
    val launchApp: VirtualAppId? = null,
    val requestReboot: Boolean = false,
    val requestScreenshot: Boolean = false,
    val toggleExtraApp: Pair<VirtualAppId, Boolean>? = null
)

object VirtualShellEngine {

    fun defaultVfs(device: VirtualDeviceEntity): Map<String, VfsNode> {
        val now = System.currentTimeMillis()
        return linkedMapOf(
            "/" to VfsNode("/", isDirectory = true, modifiedAt = now),
            "/sdcard" to VfsNode("/sdcard", isDirectory = true, modifiedAt = now),
            "/sdcard/Download" to VfsNode("/sdcard/Download", isDirectory = true, modifiedAt = now),
            "/sdcard/Documents" to VfsNode("/sdcard/Documents", isDirectory = true, modifiedAt = now),
            "/sdcard/Pictures" to VfsNode("/sdcard/Pictures", isDirectory = true, modifiedAt = now),
            "/system" to VfsNode("/system", isDirectory = true, modifiedAt = now),
            "/data" to VfsNode("/data", isDirectory = true, modifiedAt = now),
            "/data/local" to VfsNode("/data/local", isDirectory = true, modifiedAt = now),
            "/sdcard/Documents/leia-me.txt" to VfsNode(
                "/sdcard/Documents/leia-me.txt",
                isDirectory = false,
                content = "DroidBox OS Sandbox\nDispositivo: ${device.name}\nAndroid ${device.androidVersion} (API ${device.apiLevel})\nArquitetura: ${device.cpuAbi}\n\nDica: use 'help' no Terminal para listar comandos ADB/Shell.",
                modifiedAt = now
            ),
            "/sdcard/Download/notas_release.md" to VfsNode(
                "/sdcard/Download/notas_release.md",
                isDirectory = false,
                content = "# DroidBox Build Log\n- Kernel virtual 6.6 LTS inicializado\n- SurfaceFlinger em ${if (device.dpi >= 420) "120Hz" else "90Hz"}\n- Modo sandbox seguro ativo",
                modifiedAt = now
            ),
            "/system/build.prop" to VfsNode(
                "/system/build.prop",
                isDirectory = false,
                content = buildString {
                    appendLine("ro.product.model=${device.name}")
                    appendLine("ro.product.device=${device.model.substringAfter('/')}")
                    appendLine("ro.build.version.release=${device.androidVersion}")
                    appendLine("ro.build.version.sdk=${device.apiLevel}")
                    appendLine("ro.product.cpu.abi=${device.cpuAbi}")
                    appendLine("ro.sf.lcd_density=${device.dpi}")
                    appendLine("ro.droidbox.sandbox=true")
                },
                modifiedAt = now
            )
        )
    }

    fun normalizePath(cwd: String, target: String): String {
        val raw = if (target.startsWith("/")) target else "${cwd.trimEnd('/')}/$target"
        val parts = raw.split("/")
        val stack = ArrayDeque<String>()
        for (part in parts) {
            when (part) {
                "", "." -> Unit
                ".." -> if (stack.isNotEmpty()) stack.removeLast()
                else -> stack.addLast(part)
            }
        }
        return if (stack.isEmpty()) "/" else "/" + stack.joinToString("/")
    }

    fun execute(
        rawCommand: String,
        cwd: String,
        vfs: Map<String, VfsNode>,
        device: VirtualDeviceEntity,
        hardware: HardwareState,
        openApps: List<VirtualAppId>,
        recentLogs: List<LogEntry>,
        uptimeSeconds: Long
    ): ShellResult {
        val trimmed = rawCommand.trim()
        if (trimmed.isEmpty()) return ShellResult("")

        // Handle echo redirect: echo text > file
        if (trimmed.startsWith("echo ") && trimmed.contains(">")) {
            val idx = trimmed.indexOf(">")
            val textPart = trimmed.substring(5, idx).trim().trim('"', '\'')
            val targetRaw = trimmed.substring(idx + 1).trim()
            if (targetRaw.isEmpty()) {
                return ShellResult("echo: caminho de destino ausente", isError = true)
            }
            val destPath = normalizePath(cwd, targetRaw)
            val parent = destPath.substringBeforeLast("/", "").ifEmpty { "/" }
            if (vfs[parent]?.isDirectory != true) {
                return ShellResult("echo: diretório inexistente: $parent", isError = true)
            }
            val copy = vfs.toMutableMap()
            copy[destPath] = VfsNode(destPath, isDirectory = false, content = textPart)
            return ShellResult("Gravado em $destPath (${textPart.toByteArray().size} B)", updatedVfs = copy)
        }

        val tokens = tokenize(trimmed)
        val cmd = tokens.firstOrNull()?.lowercase() ?: return ShellResult("")
        val args = tokens.drop(1)

        return when (cmd) {
            "help" -> ShellResult(
                """
                Comandos disponíveis (DroidBox Shell):
                  ls [dir]             Lista arquivos e pastas
                  cd <dir>             Muda o diretório atual
                  pwd                  Mostra diretório atual
                  cat <arquivo>        Lê conteúdo do arquivo
                  mkdir <pasta>        Cria uma nova pasta
                  touch <arquivo>      Cria arquivo vazio
                  rm <caminho>         Remove arquivo ou pasta vazia
                  echo <txt> > <arq>   Grava texto em arquivo
                  uname -a             Info do kernel virtual
                  getprop [chave]      Propriedades Android
                  pm list packages     Lista pacotes instalados
                  pm install <app>     Instala app extra (arcade/monitor/quadro)
                  pm uninstall <app>   Remove app extra
                  am start <app>       Abre um app virtual
                  dumpsys battery      Status da bateria virtual
                  dumpsys meminfo      Uso de memória RAM
                  ps                   Processos ativos
                  df -h                Armazenamento virtual
                  wm size / density    Resolução e DPI
                  ip addr              Endereço de rede virtual
                  logcat               Últimas linhas de log
                  screencap            Captura tela em /sdcard/Pictures
                  date | uptime | id   Informações de sessão
                  whoami | clear | reboot
                """.trimIndent()
            )

            "clear" -> ShellResult("", clearScreen = true)
            "pwd" -> ShellResult(cwd)
            "whoami" -> ShellResult("shell")
            "hostname" -> ShellResult("droidbox-${device.model.substringAfter('/')}")
            "id" -> ShellResult("uid=2000(shell) gid=2000(shell) groups=1004(input),1007(log),1015(sdcard_rw)")
            "date" -> ShellResult(SimpleDateFormat("EEE MMM dd HH:mm:ss z yyyy", Locale("pt", "BR")).format(Date()))
            "uptime" -> {
                val mins = uptimeSeconds / 60
                val secs = uptimeSeconds % 60
                ShellResult("up ${mins}m ${secs}s, load average: 0.42, 0.31, 0.19")
            }

            "echo" -> ShellResult(args.joinToString(" ").trim('"', '\''))

            "ls" -> {
                val showLong = args.contains("-l") || args.contains("-la") || args.contains("-al")
                val targetArg = args.firstOrNull { !it.startsWith("-") }
                val targetPath = if (targetArg != null) normalizePath(cwd, targetArg) else cwd
                val node = vfs[targetPath]
                if (node == null) {
                    ShellResult("ls: $targetPath: Arquivo ou diretório inexistente", isError = true)
                } else if (!node.isDirectory) {
                    ShellResult(node.path.substringAfterLast('/'))
                } else {
                    val prefix = if (targetPath == "/") "/" else "$targetPath/"
                    val children = vfs.values.filter {
                        it.path != targetPath && it.path.startsWith(prefix) &&
                            !it.path.removePrefix(prefix).contains("/")
                    }.sortedWith(compareBy({ !it.isDirectory }, { it.path }))
                    if (children.isEmpty()) {
                        ShellResult("(diretório vazio)")
                    } else if (showLong) {
                        val fmt = SimpleDateFormat("dd/MM HH:mm", Locale.US)
                        ShellResult(
                            children.joinToString("\n") {
                                val perm = if (it.isDirectory) "drwxr-xr-x" else "-rw-r--r--"
                                val name = it.path.substringAfterLast('/') + if (it.isDirectory) "/" else ""
                                "$perm  ${it.sizeBytes.toString().padStart(5)}  ${fmt.format(Date(it.modifiedAt))}  $name"
                            }
                        )
                    } else {
                        ShellResult(
                            children.joinToString("  ") {
                                it.path.substringAfterLast('/') + if (it.isDirectory) "/" else ""
                            }
                        )
                    }
                }
            }

            "cd" -> {
                val destArg = args.firstOrNull() ?: "/sdcard"
                val dest = normalizePath(cwd, destArg)
                val node = vfs[dest]
                when {
                    node == null -> ShellResult("cd: $dest: Diretório inexistente", isError = true)
                    !node.isDirectory -> ShellResult("cd: $dest: Não é um diretório", isError = true)
                    else -> ShellResult("", newCwd = dest)
                }
            }

            "cat" -> {
                val targetArg = args.firstOrNull()
                    ?: return ShellResult("cat: informe o arquivo", isError = true)
                val dest = normalizePath(cwd, targetArg)
                val node = vfs[dest]
                when {
                    node == null -> ShellResult("cat: $dest: Não encontrado", isError = true)
                    node.isDirectory -> ShellResult("cat: $dest: É um diretório", isError = true)
                    else -> ShellResult(node.content.ifEmpty { "(arquivo vazio)" })
                }
            }

            "mkdir" -> {
                val targetArg = args.firstOrNull()
                    ?: return ShellResult("mkdir: informe o nome da pasta", isError = true)
                val dest = normalizePath(cwd, targetArg)
                if (vfs.containsKey(dest)) {
                    ShellResult("mkdir: $dest já existe", isError = true)
                } else {
                    val parent = dest.substringBeforeLast("/", "").ifEmpty { "/" }
                    if (vfs[parent]?.isDirectory != true) {
                        ShellResult("mkdir: diretório pai inexistente: $parent", isError = true)
                    } else {
                        val copy = vfs.toMutableMap()
                        copy[dest] = VfsNode(dest, isDirectory = true)
                        ShellResult("Pasta criada: $dest", updatedVfs = copy)
                    }
                }
            }

            "touch" -> {
                val targetArg = args.firstOrNull()
                    ?: return ShellResult("touch: informe o nome do arquivo", isError = true)
                val dest = normalizePath(cwd, targetArg)
                val parent = dest.substringBeforeLast("/", "").ifEmpty { "/" }
                if (vfs[parent]?.isDirectory != true) {
                    ShellResult("touch: diretório inexistente: $parent", isError = true)
                } else {
                    val copy = vfs.toMutableMap()
                    val existing = copy[dest]
                    copy[dest] = existing?.copy(modifiedAt = System.currentTimeMillis())
                        ?: VfsNode(dest, isDirectory = false, content = "")
                    ShellResult("OK: $dest", updatedVfs = copy)
                }
            }

            "rm" -> {
                val targetArg = args.lastOrNull { !it.startsWith("-") }
                    ?: return ShellResult("rm: informe o caminho", isError = true)
                val recursive = args.any { it.contains("r") }
                val dest = normalizePath(cwd, targetArg)
                if (dest == "/" || dest == "/sdcard" || dest == "/system" || dest == "/data") {
                    return ShellResult("rm: diretório protegido pelo sandbox", isError = true)
                }
                val node = vfs[dest]
                    ?: return ShellResult("rm: $dest não encontrado", isError = true)
                val prefix = "$dest/"
                val childrenKeys = vfs.keys.filter { it.startsWith(prefix) }
                if (node.isDirectory && childrenKeys.isNotEmpty() && !recursive) {
                    ShellResult("rm: diretório não está vazio (use rm -r)", isError = true)
                } else {
                    val copy = vfs.toMutableMap()
                    copy.remove(dest)
                    childrenKeys.forEach { copy.remove(it) }
                    ShellResult("Removido: $dest", updatedVfs = copy)
                }
            }

            "uname" -> ShellResult(
                "Linux droidbox 6.6.48-virtual-gki #1 SMP PREEMPT ${device.cpuAbi} Android ${device.androidVersion}"
            )

            "getprop" -> {
                val props = linkedMapOf(
                    "ro.product.model" to device.name,
                    "ro.product.brand" to device.model.substringBefore('/').replaceFirstChar { it.uppercase() },
                    "ro.build.version.release" to device.androidVersion,
                    "ro.build.version.sdk" to device.apiLevel.toString(),
                    "ro.product.cpu.abi" to device.cpuAbi,
                    "ro.sf.lcd_density" to device.dpi.toString(),
                    "gsm.sim.state" to if (hardware.airplaneMode) "ABSENT" else "READY",
                    "sys.boot_completed" to "1",
                    "ro.droidbox.mode" to "sandbox-local"
                )
                val key = args.firstOrNull()
                if (key != null) {
                    ShellResult(props[key] ?: "(propriedade não definida)")
                } else {
                    ShellResult(props.entries.joinToString("\n") { "[${it.key}]: [${it.value}]" })
                }
            }

            "pm" -> handlePm(args, device)
            "am" -> handleAm(args)

            "dumpsys" -> when (args.firstOrNull()?.lowercase()) {
                "battery" -> ShellResult(
                    """
                    Current Battery Service state (virtual):
                      AC powered: ${hardware.isCharging}
                      level: ${hardware.batteryLevel}
                      scale: 100
                      status: ${if (hardware.isCharging) "2 (CHARGING)" else "3 (DISCHARGING)"}
                      temperature: ${305 + (100 - hardware.batteryLevel) / 4}
                      technology: Li-ion (Simulado)
                    """.trimIndent()
                )
                "meminfo" -> {
                    val totalKb = device.ramGb * 1024 * 1024
                    val usedKb = ((totalKb * 0.28) + openApps.size * 240_000).toLong().coerceAtMost(totalKb.toLong() - 256_000)
                    val freeKb = totalKb - usedKb
                    ShellResult(
                        """
                        MemTotal:  $totalKb kB (${device.ramGb} GB)
                        MemUsed:   $usedKb kB (${openApps.size} apps abertos)
                        MemFree:   $freeKb kB
                        Cached:    ${totalKb / 6} kB
                        """.trimIndent()
                    )
                }
                else -> ShellResult("dumpsys: use 'dumpsys battery' ou 'dumpsys meminfo'")
            }

            "ps" -> {
                val base = mutableListOf(
                    "PID   USER     NAME",
                    "1     root     init",
                    "142   system   system_server",
                    "210   u0_a12   com.android.systemui",
                    "308   u0_a18   com.droidbox.launcher"
                )
                openApps.forEachIndexed { idx, app ->
                    base.add("${420 + idx * 17}   u0_a${30 + idx}   ${app.packageName}")
                }
                ShellResult(base.joinToString("\n"))
            }

            "df" -> ShellResult(
                """
                Filesystem      Size  Used Avail Use% Mounted on
                /system         4.0G  2.8G  1.2G  70% /system
                /data           ${device.storageGb}G  ${(device.storageGb * 0.18).toInt()}G  ${(device.storageGb * 0.82).toInt()}G  18% /data
                /sdcard         ${device.storageGb}G  ${(device.storageGb * 0.18).toInt()}G  ${(device.storageGb * 0.82).toInt()}G  18% /sdcard
                """.trimIndent()
            )

            "wm" -> when (args.firstOrNull()?.lowercase()) {
                "size" -> ShellResult("Physical size: ${device.resolution.replace(" × ", "x")}")
                "density" -> ShellResult("Physical density: ${device.dpi}")
                else -> ShellResult("wm: use 'wm size' ou 'wm density'")
            }

            "ip" -> {
                val status = if (hardware.airplaneMode) "DOWN (Modo Avião)" else "UP (${hardware.networkMode.label})"
                val ip = when {
                    hardware.airplaneMode -> "sem endereço"
                    hardware.networkMode.name == "WIFI" -> "10.0.2.15/24"
                    else -> "100.64.12.8/24"
                }
                ShellResult("wlan0: $status\n    inet $ip  brd 10.0.2.255\n    gps ${hardware.gpsPreset.latitude}, ${hardware.gpsPreset.longitude}")
            }

            "logcat" -> {
                val slice = recentLogs.takeLast(8)
                if (slice.isEmpty()) ShellResult("(sem logs)")
                else ShellResult(slice.joinToString("\n") { "${it.timestamp} ${it.level.tag}/${it.tag}: ${it.message}" })
            }

            "screencap" -> ShellResult("Capturando framebuffer virtual...", requestScreenshot = true)
            "reboot" -> ShellResult("Reiniciando máquina virtual ${device.name}...", requestReboot = true)

            else -> ShellResult("sh: $cmd: comando não encontrado. Digite 'help'.", isError = true)
        }
    }

    private fun handlePm(args: List<String>, device: VirtualDeviceEntity): ShellResult {
        if (args.size >= 2 && args[0] == "list" && args[1] == "packages") {
            val extras = device.installedExtras()
            val installed = VirtualAppId.entries.filter { it.isCore || it in extras }
            return ShellResult(installed.joinToString("\n") { "package:${it.packageName}" })
        }
        if (args.size >= 2 && (args[0] == "install" || args[0] == "uninstall")) {
            val app = VirtualAppId.fromPackageOrName(args[1])
                ?: return ShellResult("pm: pacote não encontrado (${args[1]}). Extras: arcade, monitor, quadro", isError = true)
            if (app.isCore) {
                return ShellResult("pm: app de sistema não pode ser modificado", isError = true)
            }
            val install = args[0] == "install"
            return ShellResult(
                if (install) "Success: ${app.label} instalado" else "Success: ${app.label} desinstalado",
                toggleExtraApp = app to install
            )
        }
        return ShellResult("pm: use 'pm list packages', 'pm install <app>' ou 'pm uninstall <app>'")
    }

    private fun handleAm(args: List<String>): ShellResult {
        if (args.size >= 2 && args[0] == "start") {
            val raw = args.drop(1).firstOrNull { it != "-n" } ?: ""
            val app = VirtualAppId.fromPackageOrName(raw)
                ?: return ShellResult("am start: app não encontrado ($raw)", isError = true)
            return ShellResult("Starting: Intent { cmp=${app.packageName} }", launchApp = app)
        }
        return ShellResult("am: use 'am start <terminal|files|calc|notes|clock|settings|arcade|monitor|quadro|apk>'")
    }

    private fun tokenize(input: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuote: Char? = null
        for (ch in input) {
            when {
                inQuote != null && ch == inQuote -> inQuote = null
                inQuote == null && (ch == '"' || ch == '\'') -> inQuote = ch
                inQuote == null && ch.isWhitespace() -> {
                    if (current.isNotEmpty()) {
                        result.add(current.toString())
                        current.clear()
                    }
                }
                else -> current.append(ch)
            }
        }
        if (current.isNotEmpty()) result.add(current.toString())
        return result
    }
}
