@file:OptIn(ExperimentalMaterial3Api::class)

package com.frpdroid.app

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CallSplit
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.InsertDriveFile
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Power
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material.icons.outlined.Upload
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.coroutines.delay
import androidx.compose.ui.layout.layout
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import com.frpdroid.app.liquid.LiquidBottomTab
import com.frpdroid.app.liquid.LiquidBottomTabs
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop

// ---------- 主题状态与配色 ----------
object ThemePrefs {
    var isDark by mutableStateOf(false)
}

internal val C_BG: Color get() = if (ThemePrefs.isDark) Color(0xFF0C1119) else Color(0xFFF2F5F9)          // 主背景
internal val C_SURFACE: Color get() = if (ThemePrefs.isDark) Color(0xFF151E2E) else Color(0xFFFFFFFF)     // 卡片背景
internal val C_SURFACE_2: Color get() = if (ThemePrefs.isDark) Color(0xFF1D2A3E) else Color(0xFFE9EEF5)   // 次级卡片 / 输入框背景
internal val C_STROKE: Color get() = if (ThemePrefs.isDark) Color(0xFF27364F) else Color(0xFFD5DEE9)      // 描边
internal val C_PRIMARY: Color get() = if (ThemePrefs.isDark) Color(0xFF4D8DFF) else Color(0xFF2F6FE0)     // 品牌蓝
internal val C_PRIMARY_DEEP = Color(0xFF2E6BD6)
internal val C_ACCENT: Color get() = if (ThemePrefs.isDark) Color(0xFF8B5CF6) else Color(0xFF7C3AED)      // 品牌紫
internal val C_CYAN: Color get() = if (ThemePrefs.isDark) Color(0xFF22D3EE) else Color(0xFF0EA5E9)
internal val C_GREEN: Color get() = if (ThemePrefs.isDark) Color(0xFF34D399) else Color(0xFF10B981)
internal val C_RED: Color get() = if (ThemePrefs.isDark) Color(0xFFF87171) else Color(0xFFEF4444)
internal val C_ORANGE: Color get() = if (ThemePrefs.isDark) Color(0xFFFBBF24) else Color(0xFFF59E0B)
internal val C_TEXT_MAIN: Color get() = if (ThemePrefs.isDark) Color(0xFFE2E8F0) else Color(0xFF1E293B)   // 主文本
internal val C_TEXT: Color get() = if (ThemePrefs.isDark) Color(0xFF8B98AC) else Color(0xFF64748B)        // 次级文本

private val GRAD_BRAND: Brush get() = Brush.linearGradient(listOf(C_PRIMARY, C_ACCENT))
private val GRAD_RUN: Brush get() = Brush.linearGradient(listOf(C_GREEN, C_CYAN))
private val GRAD_STOP: Brush get() = Brush.linearGradient(listOf(C_PRIMARY, C_ACCENT))

// ---------- 工具函数 ----------

fun savePrefs(
    ctx: Context, addr: String, port: String, tok: String, user: String, metadatas: String,
    proxies: List<ProxyConfig>, visitors: List<ProxyConfig>,
    autoStart: Boolean, notifEnabled: Boolean, lang: String,
) {
    val prefs = ctx.getSharedPreferences("frp_config", Context.MODE_PRIVATE)
    prefs.edit()
        .putString("addr", addr)
        .putString("port", port)
        .putString("tok", tok)
        .putString("user", user)
        .putString("metadatas", metadatas)
        .putString("proxies", listToJson(proxies))
        .putString("visitors", listToJson(visitors))
        .putBoolean("auto_start", autoStart)
        .putBoolean("notif_enabled", notifEnabled)
        .putString("lang", lang)
        .apply()
}

fun loadProxies(prefs: SharedPreferences, key: String = "proxies"): List<ProxyConfig> = try {
    val arr = JSONArray(prefs.getString(key, "[]") ?: "[]")
    (0 until arr.length()).map { ProxyConfig.fromJson(arr.getJSONObject(it)) }
} catch (e: Exception) {
    emptyList()
}

fun listToJson(list: List<ProxyConfig>): String {
    val arr = JSONArray()
    for (p in list) arr.put(p.toJson())
    return arr.toString()
}

fun serversToJson(list: List<ServerConfig>): String {
    val arr = JSONArray()
    for (s in list) arr.put(s.toJson())
    return arr.toString()
}

fun loadServers(prefs: SharedPreferences): List<ServerConfig> {
    val raw = prefs.getString("servers", null)
    if (!raw.isNullOrBlank()) {
        try {
            val arr = JSONArray(raw)
            return (0 until arr.length()).map { ServerConfig.fromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            return migrateServers(prefs)
        }
    }
    return migrateServers(prefs)
}

fun migrateServers(prefs: SharedPreferences): List<ServerConfig> {
    val addr = prefs.getString("addr", "") ?: ""
    val port = prefs.getString("port", "7000") ?: "7000"
    val tok = prefs.getString("tok", "") ?: ""
    val user = prefs.getString("user", "") ?: ""
    val metadatas = prefs.getString("metadatas", "") ?: ""
    val proxies = loadProxies(prefs, "proxies")
    val visitors = loadProxies(prefs, "visitors")
    val name = if (addr.isBlank()) "Server 1" else addr
    return listOf(ServerConfig(1, name, addr, port, tok, user, metadatas, proxies, visitors))
}

fun loadCurrentId(prefs: SharedPreferences, servers: List<ServerConfig>): Int {
    val id = prefs.getInt("current_server", -1)
    if (servers.any { it.id == id }) return id
    return servers.firstOrNull()?.id ?: -1
}

// ---------- TOML 生成 ----------

fun buildToml(
    addr: String, port: String, tok: String, user: String, metadatas: String,
    proxies: List<ProxyConfig>, visitors: List<ProxyConfig>,
): String {
    val sb = StringBuilder()
    sb.append("serverAddr = \"$addr\"\n")
    sb.append("serverPort = $port\n")
    if (tok.isNotBlank()) {
        sb.append("\n")
        sb.append("auth.token = \"$tok\"\n")
    }
    if (user.isNotBlank()) {
        sb.append("user = \"$user\"\n")
    }
    if (metadatas.isNotBlank()) {
        val entries = metadatas.split(",").map { it.trim() }.filter { it.contains("=") }
        if (entries.isNotEmpty()) {
            val kv = entries.joinToString(", ") { e ->
                val parts = e.split("=", limit = 2)
                "\"${parts[0].trim()}\" = \"${parts[1].trim()}\""
            }
            sb.append("metadatas = { $kv }\n")
        }
    }
    for (p in proxies) writeProxy(sb, p)
    for (v in visitors) writeVisitor(sb, v)
    return sb.toString()
}

fun writeProxy(sb: StringBuilder, p: ProxyConfig) {
    sb.append("\n")
    sb.append("[[proxies]]\n")
    sb.append("name = \"${p.name}\"\n")
    sb.append("type = \"${p.type}\"\n")
    if (p.localIP.isNotBlank() && p.type !in listOf("http", "https", "tcpmux")) {
        sb.append("localIP = \"${p.localIP}\"\n")
    }
    if (p.localPort.isNotBlank()) {
        sb.append("localPort = ${p.localPort}\n")
    }
    if (p.remotePort.isNotBlank() && p.type in listOf("tcp", "udp")) {
        sb.append("remotePort = ${p.remotePort}\n")
    }
    if (p.customDomains.isNotBlank() && p.type in listOf("http", "https", "tcpmux")) {
        val domains = p.customDomains.split(",").map { it.trim() }.filter { it.isNotBlank() }
        sb.append("customDomains = [" + domains.joinToString(", ") { "\"$it\"" } + "]\n")
    }
    if (p.multiplexer.isNotBlank() && p.type == "tcpmux") {
        sb.append("multiplexer = \"${p.multiplexer}\"\n")
    }
    if (p.secretKey.isNotBlank() && p.type in listOf("stcp", "xtcp")) {
        sb.append("secretKey = \"${p.secretKey}\"\n")
    }
    if (p.pluginType.isBlank()) return
    sb.append("[proxies.plugin]\n")
    sb.append("type = \"${p.pluginType}\"\n")
    when (p.pluginType) {
        "static_file" -> {
            if (p.localPath.isNotBlank()) sb.append("localPath = \"${p.localPath}\"\n")
            if (p.stripPrefix.isNotBlank()) sb.append("stripPrefix = \"${p.stripPrefix}\"\n")
            if (p.httpUser.isNotBlank()) sb.append("httpUser = \"${p.httpUser}\"\n")
            if (p.httpPassword.isNotBlank()) sb.append("httpPassword = \"${p.httpPassword}\"\n")
        }
        "unix_domain_socket" -> {
            if (p.unixPath.isNotBlank()) sb.append("unixPath = \"${p.unixPath}\"\n")
        }
        "https2http" -> {
            if (p.localAddr.isNotBlank()) sb.append("localAddr = \"${p.localAddr}\"\n")
            if (p.crtPath.isNotBlank()) sb.append("crtPath = \"${p.crtPath}\"\n")
            if (p.keyPath.isNotBlank()) sb.append("keyPath = \"${p.keyPath}\"\n")
            if (p.hostHeaderRewrite.isNotBlank()) sb.append("hostHeaderRewrite = \"${p.hostHeaderRewrite}\"\n")
            val headers = p.requestHeaders.split(",").map { it.trim() }.filter { it.contains("=") }
            for (h in headers) {
                val parts = h.split("=", limit = 2)
                if (parts.size == 2) {
                    sb.append("requestHeaders.set.${parts[0]} = \"${parts[1]}\"\n")
                }
            }
        }
    }
}

fun writeVisitor(sb: StringBuilder, v: ProxyConfig) {
    sb.append("\n")
    sb.append("[[visitors]]\n")
    sb.append("name = \"${v.name}\"\n")
    sb.append("type = \"${v.type}\"\n")
    if (v.serverName.isNotBlank()) sb.append("serverName = \"${v.serverName}\"\n")
    if (v.secretKey.isNotBlank()) sb.append("secretKey = \"${v.secretKey}\"\n")
    if (v.bindAddr.isNotBlank()) sb.append("bindAddr = \"${v.bindAddr}\"\n")
    if (v.bindPort.isNotBlank()) sb.append("bindPort = ${v.bindPort}\n")
    if (v.fallbackTo.isNotBlank()) sb.append("fallbackTo = \"${v.fallbackTo}\"\n")
    if (v.fallbackTimeoutMs.isNotBlank()) sb.append("fallbackTimeoutMs = ${v.fallbackTimeoutMs}\n")
    sb.append("keepTunnelOpen = ${v.keepTunnelOpen}\n")
}

// ---------- TOML 解析（导入） ----------

fun parseConfig(content: String): ParsedConfig? {
    try {
        var addr = ""
        var port = ""
        var tok = ""
        var user = ""
        var meta = ""
        val proxies = ArrayList<ProxyConfig>()
        val visitors = ArrayList<ProxyConfig>()
        var inSection = ""
        var inPlugin = false
        var current = ProxyConfig()
        val lines = content.lines()
        for (rawLine in lines) {
            val line = rawLine.trim()
            if (line.isEmpty() || line.startsWith("#")) continue
            when {
                line.startsWith("[[proxies]]") -> {
                    flushSection(inSection, current, proxies, visitors)
                    inSection = "proxies"
                    inPlugin = false
                    current = ProxyConfig()
                }
                line.startsWith("[[visitors]]") -> {
                    flushSection(inSection, current, proxies, visitors)
                    inSection = "visitors"
                    inPlugin = false
                    current = ProxyConfig(isVisitor = true)
                }
                line.startsWith("[proxies.plugin]") -> {
                    inPlugin = true
                }
                line.startsWith("serverAddr") -> addr = valueOf(line)
                line.startsWith("serverPort") -> port = valueOf(line)
                line.startsWith("auth.token") -> tok = valueOf(line)
                line.startsWith("user") -> user = valueOf(line)
                line.startsWith("metadatas") -> meta = parseMetadatas(valueOf(line))
                else -> {
                    if (inSection.isEmpty()) continue
                    val kv = line.split("=", limit = 2)
                    if (kv.size != 2) continue
                    val key = kv[0].trim()
                    val rawVal = kv[1].trim()
                    if (inPlugin) {
                        when (key) {
                            "type" -> current.pluginType = rawVal.trim('"')
                            "localPath" -> current.localPath = rawVal.trim('"')
                            "stripPrefix" -> current.stripPrefix = rawVal.trim('"')
                            "httpUser" -> current.httpUser = rawVal.trim('"')
                            "httpPassword" -> current.httpPassword = rawVal.trim('"')
                            "unixPath" -> current.unixPath = rawVal.trim('"')
                            "localAddr" -> current.localAddr = rawVal.trim('"')
                            "crtPath" -> current.crtPath = rawVal.trim('"')
                            "keyPath" -> current.keyPath = rawVal.trim('"')
                            "hostHeaderRewrite" -> current.hostHeaderRewrite = rawVal.trim('"')
                        }
                    } else {
                        when (key) {
                            "name" -> current.name = rawVal.trim('"')
                            "type" -> current.type = rawVal.trim('"')
                            "localIP" -> current.localIP = rawVal.trim('"')
                            "localPort" -> current.localPort = rawVal.trim('"')
                            "remotePort" -> current.remotePort = rawVal.trim('"')
                            "customDomains" -> current.customDomains = rawVal.trim('"', '[', ']').replace("\"", "")
                            "multiplexer" -> current.multiplexer = rawVal.trim('"')
                            "secretKey" -> current.secretKey = rawVal.trim('"')
                            "serverName" -> current.serverName = rawVal.trim('"')
                            "bindAddr" -> current.bindAddr = rawVal.trim('"')
                            "bindPort" -> current.bindPort = rawVal.trim('"')
                            "fallbackTo" -> current.fallbackTo = rawVal.trim('"')
                            "fallbackTimeoutMs" -> current.fallbackTimeoutMs = rawVal.trim('"')
                            "keepTunnelOpen" -> current.keepTunnelOpen = rawVal.trim().toBoolean()
                        }
                    }
                }
            }
        }
        flushSection(inSection, current, proxies, visitors)
        if (addr.isEmpty()) return null
        if (port.isEmpty()) port = "7000"
        return ParsedConfig(addr, port, tok, user, meta, proxies, visitors)
    } catch (e: Exception) {
        return null
    }
}

private fun valueOf(line: String): String {
    val idx = line.indexOf('=')
    if (idx < 0) return ""
    return line.substring(idx + 1).trim().trim('"')
}

/** 解析 TOML 内联表 metadatas = { "password" = "52539", "a" = "b" } → "password=52539, a=b" */
private fun parseMetadatas(raw: String): String {
    val inner = raw.trim().removePrefix("{").removeSuffix("}").trim()
    if (inner.isEmpty()) return ""
    val parts = ArrayList<String>()
    var depth = 0
    var cur = StringBuilder()
    for (ch in inner) {
        when (ch) {
            '"', '\'' -> cur.append(ch)
            '{' -> { depth++; cur.append(ch) }
            '}' -> { depth--; cur.append(ch) }
            ',' -> if (depth == 0) { parts.add(cur.toString()); cur = StringBuilder() } else cur.append(ch)
            else -> cur.append(ch)
        }
    }
    if (cur.isNotEmpty()) parts.add(cur.toString())
    return parts.map { p ->
        val idx = p.indexOf('=')
        if (idx < 0) p.trim() else "${p.substring(0, idx).trim().trim('"', '\'')}=${p.substring(idx + 1).trim().trim('"', '\'')}"
    }.joinToString(", ")
}

private fun flushSection(
    section: String, current: ProxyConfig,
    proxies: ArrayList<ProxyConfig>, visitors: ArrayList<ProxyConfig>,
) {
    if (section == "proxies" && current.name.isNotBlank()) proxies.add(current)
    if (section == "visitors" && current.name.isNotBlank()) visitors.add(current)
}

// ---------- 版本 & 格式化 ----------

private var cachedFrpVersion: String? = null
private var cachedCfVersion: String? = null

fun appVersionName(ctx: Context): String = try {
    ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "4.1.4"
} catch (e: Exception) {
    "4.1.4"
}

fun frpVersion(ctx: Context): String {
    cachedFrpVersion?.let { return it }
    var v = "frp"
    try {
        val binary = File(ctx.applicationInfo.nativeLibraryDir, "libfrpc.so")
        if (binary.exists()) {
            binary.setExecutable(true)
            val out = ProcessBuilder(binary.absolutePath, "-v")
                .redirectErrorStream(true).start().inputStream
                .bufferedReader().readText().trim()
            var ver = out.substringAfter("v")
            for (i in ver.indices) {
                if (!(ver[i].isDigit() || ver[i] == '.')) {
                    ver = ver.substring(0, i)
                    break
                }
            }
            v = if (ver.isBlank()) (if (out.isBlank()) "frp" else out) else "v$ver"
        }
    } catch (e: Exception) {
    }
    cachedFrpVersion = v
    return v
}

fun cloudflaredVersion(ctx: Context): String {
    cachedCfVersion?.let { return it }
    var v = "cloudflared"
    try {
        val binary = File(ctx.applicationInfo.nativeLibraryDir, "libcloudflared.so")
        if (binary.exists()) {
            binary.setExecutable(true)
            val out = ProcessBuilder(binary.absolutePath, "--version")
                .redirectErrorStream(true).start().inputStream
                .bufferedReader().readText().trim()
            val ver = out.substringAfter("version ")
            v = if (ver.isBlank()) (if (out.isBlank()) "cloudflared" else out) else ver.trim().substringBefore(" (")
        }
    } catch (e: Exception) {
    }
    cachedCfVersion = v
    return v
}

fun formatBytes(bytes: Long): String = when {
    bytes < 1024 -> "$bytes B"
    bytes / 1024.0 < 1024.0 -> String.format(Locale.US, "%.1f KB", bytes / 1024.0)
    bytes / 1024.0 / 1024.0 < 1024.0 -> String.format(Locale.US, "%.1f MB", bytes / 1024.0 / 1024.0)
    else -> String.format(Locale.US, "%.2f GB", bytes / 1024.0 / 1024.0 / 1024.0)
}

fun formatTraffic(bytes: Long, speed: Long): String = "${formatBytes(bytes)}  ·  ${formatBytes(speed)}/s"

/** 代理类型 png 图标资源；无对应 png 的类型返回 null（回退 Material 图标） */
fun proxyTypeIconRes(type: String): Int? = when (type) {
    "tcp" -> R.drawable.ic_type_tcp
    "udp" -> R.drawable.ic_type_udp
    "http" -> R.drawable.ic_type_http
    "https" -> R.drawable.ic_type_https
    "tcpmux" -> R.drawable.ic_type_tcpmux
    "stcp" -> R.drawable.ic_type_stcp
    "xtcp" -> R.drawable.ic_type_xtcp
    "unix_domain_socket" -> R.drawable.ic_type_unix
    else -> null
}

fun proxyTypeIcon(type: String): ImageVector = when (type) {
    "static_file" -> Icons.Outlined.InsertDriveFile
    "https2http" -> Icons.Outlined.SyncAlt
    else -> Icons.Outlined.SwapHoriz
}

fun proxyTypeColor(type: String): Color = when (type) {
    "tcpmux" -> C_ORANGE
    "tcp" -> C_PRIMARY
    "udp" -> C_CYAN
    "http" -> C_RED
    "stcp" -> C_TEXT
    "xtcp" -> C_ACCENT
    "https" -> C_GREEN
    else -> C_TEXT
}

// ---------- UI 主题 ----------

@Composable
fun BlueTheme(content: @Composable () -> Unit) {
    val scheme = if (ThemePrefs.isDark) {
        darkColorScheme(
            primary = C_PRIMARY,
            onPrimary = Color.White,
            background = C_BG,
            onBackground = C_TEXT_MAIN,
            surface = C_SURFACE,
            onSurface = C_TEXT_MAIN,
            surfaceVariant = C_SURFACE_2,
            onSurfaceVariant = C_TEXT,
            outline = C_STROKE,
            secondary = C_ACCENT,
            onSecondary = Color.White,
            error = C_RED,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = C_PRIMARY,
            onPrimary = Color.White,
            background = C_BG,
            onBackground = C_TEXT_MAIN,
            surface = C_SURFACE,
            onSurface = C_TEXT_MAIN,
            surfaceVariant = C_SURFACE_2,
            onSurfaceVariant = C_TEXT,
            outline = C_STROKE,
            secondary = C_ACCENT,
            onSecondary = Color.White,
            error = C_RED,
            onError = Color.White,
        )
    }
    MaterialTheme(
        colorScheme = scheme,
        content = content,
    )
}

// ---------- 通用卡片 ----------

@Composable
fun GroupCard(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .background(C_SURFACE, shape)
            .padding(20.dp),
        content = content,
    )
}

/** 分组标题（小节标题 + 可选操作） */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = C_TEXT)
        if (action != null) action()
    }
}

// ---------- 底部浮动导航 ----------

/**
 * 保活但不显示：子节点照常参与组合（状态、LaunchedEffect 都在），
 * 但既不测量也不布局，因此不会被绘制，也不会进入导航栏的 backdrop 取样。
 */
private fun Modifier.hiddenPage(): Modifier = this.layout { _, _ -> layout(0, 0) { } }
/** FrpDroid adapter around Kyant's LiquidBottomTabs, keeping the app's own tabs and content. */
@Composable
fun FloatingGlassBar(
    tab: Int,
    onTab: (Int) -> Unit,
    items: List<Triple<String, Int, Int>>,
    labelOf: (String) -> String,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    if (items.isEmpty()) return
    var indicatorTab by rememberSaveable { mutableStateOf(tab) }
    val selectTab: (Int) -> Unit = { index ->
        indicatorTab = index
        onTab(index)
    }
    LiquidBottomTabs(
        selectedTabIndex = { indicatorTab },
        onTabSelected = selectTab,
        backdrop = backdrop,
        tabsCount = items.size,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        items.forEachIndexed { index, item ->
            val selectedTab = indicatorTab == index
            LiquidBottomTab(
                onClick = { selectTab(index) },
                modifier = Modifier.semantics { selected = selectedTab },
            ) {
                Image(
                    painter = painterResource(if (selectedTab) item.second else item.third),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = labelOf(item.first),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (selectedTab) C_PRIMARY else C_TEXT,
                )
            }
        }
    }
}

// ---------- 主界面 ----------

private val tabItems = listOf(
    Triple("home", R.drawable.ic_home, R.drawable.ic_home),
    Triple("config", R.drawable.ic_config, R.drawable.ic_config),
    Triple("log", R.drawable.ic_log, R.drawable.ic_log),
    Triple("settings", R.drawable.ic_settings, R.drawable.ic_settings),
)

@Composable
fun AppMain() {
    val ctx = LocalContext.current
    val liquidBackdrop = rememberLayerBackdrop()
    val prefs = ctx.getSharedPreferences("frp_config", Context.MODE_PRIVATE)

    var servers by remember { mutableStateOf(loadServers(prefs)) }
    var currentId by remember { mutableStateOf(loadCurrentId(prefs, servers)) }
    val cur = servers.firstOrNull { it.id == currentId }

    var addr by rememberSaveable { mutableStateOf(prefs.getString("addr", "") ?: "") }
    var port by rememberSaveable { mutableStateOf(prefs.getString("port", "7000") ?: "7000") }
    var tok by rememberSaveable { mutableStateOf(prefs.getString("tok", "") ?: "") }
    var user by rememberSaveable { mutableStateOf(prefs.getString("user", "") ?: "") }
    var meta by rememberSaveable { mutableStateOf(prefs.getString("metadatas", "") ?: "") }
    var proxies by remember { mutableStateOf(loadProxies(prefs, "proxies")) }
    var visitors by remember { mutableStateOf(loadProxies(prefs, "visitors")) }
    var autoStart by rememberSaveable { mutableStateOf(prefs.getBoolean("auto_start", false)) }
    var autoStartCf by rememberSaveable { mutableStateOf(prefs.getBoolean("auto_start_cf", false)) }
    var cfEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("cf_enabled", false)) }
    var darkTheme by rememberSaveable { mutableStateOf(prefs.getBoolean("dark_theme", false)) }
    ThemePrefs.isDark = darkTheme
    var notifEnabled by rememberSaveable { mutableStateOf(prefs.getBoolean("notif_enabled", true)) }
    var lang by rememberSaveable { mutableStateOf(prefs.getString("lang", "zh") ?: "zh") }
    var tab by rememberSaveable { mutableStateOf(0) }

    var showProxyDialog by remember { mutableStateOf(false) }
    var editProxy by remember { mutableStateOf<ProxyConfig?>(null) }
    var isVisitor by remember { mutableStateOf(false) }
    var proxyIsNew by remember { mutableStateOf(true) }
    var showAbout by remember { mutableStateOf(false) }
    var showUpdate by remember { mutableStateOf(false) }
    var showServer by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<ParsedConfig?>(null) }

    val t = T(if (lang == "zh") T.zhMap else emptyMap(), T.enMap)

    // 已组合过的页面。切走的页面留在组合里但不参与布局绘制，
    // 切回时零组合开销，滚动位置与输入框内容也不会丢。
    val composedTabs = remember { mutableStateListOf(0) }
    LaunchedEffect(tab) { if (tab !in composedTabs) composedTabs.add(tab) }
    // 启动后空闲时把其余页面预热掉，让第一次点击也是即时的
    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(800)
        for (page in 1..3) {
            if (page !in composedTabs) composedTabs.add(page)
            withFrameNanos { }
            delay(150)
        }
    }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            try {
                val input = ctx.contentResolver.openInputStream(uri)
                val text = input?.bufferedReader()?.use { it.readText() } ?: ""
                val parsed = parseConfig(text)
                if (parsed == null) {
                    Toast.makeText(ctx, t.str("import_fail"), Toast.LENGTH_SHORT).show()
                } else {
                    pendingImport = parsed
                    showServer = false
                }
            } catch (e: Exception) {
                Toast.makeText(ctx, t.str("import_fail"), Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun commitCurrent() {
        val c = servers.firstOrNull { it.id == currentId } ?: return
        servers = servers.map {
            if (it.id == c.id) it.copy(addr = addr, port = port, tok = tok, user = user, metadatas = meta, proxies = proxies, visitors = visitors)
            else it
        }
    }

    fun saveAll() {
        commitCurrent()
        prefs.edit().putString("servers", serversToJson(servers)).putInt("current_server", currentId).apply()
        savePrefs(ctx, addr, port, tok, user, meta, proxies, visitors, autoStart, notifEnabled, lang)
    }

    fun switchServer(id: Int) {
        val target = servers.firstOrNull { it.id == id } ?: return
        commitCurrent()
        currentId = id
        prefs.edit().putInt("current_server", id).putString("servers", serversToJson(servers)).apply()
        savePrefs(ctx, target.addr, target.port, target.tok, target.user, target.metadatas, target.proxies, target.visitors, autoStart, notifEnabled, lang)
        addr = target.addr
        port = target.port
        tok = target.tok
        user = target.user
        meta = target.metadatas
        proxies = target.proxies
        visitors = target.visitors
    }

    fun deleteServer(id: Int) {
        if (servers.size <= 1) return
        val newList = servers.filter { it.id != id }
        servers = newList
        if (currentId == id) {
            currentId = newList.first().id
            prefs.edit().putInt("current_server", currentId).apply()
        }
        val c = newList.firstOrNull { it.id == currentId } ?: newList.first()
        savePrefs(ctx, c.addr, c.port, c.tok, c.user, c.metadatas, c.proxies, c.visitors, autoStart, notifEnabled, lang)
        addr = c.addr
        port = c.port
        tok = c.tok
        user = c.user
        meta = c.metadatas
        proxies = c.proxies
        visitors = c.visitors
        prefs.edit().putString("servers", serversToJson(servers)).apply()
    }

    fun doExport() {
        val toml = buildToml(addr, port, tok, user, meta, proxies, visitors)
        var exportPath = ""
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, "frpc.toml")
                    put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = ctx.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                if (uri != null) {
                    ctx.contentResolver.openOutputStream(uri)?.use { it.write(toml.toByteArray()) }
                    exportPath = "${Environment.DIRECTORY_DOWNLOADS}/frpc.toml"
                }
            } else {
                val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                dir.mkdirs()
                File(dir, "frpc.toml").writeText(toml)
                exportPath = "${dir.absolutePath}/frpc.toml"
            }
            Toast.makeText(
                ctx,
                if (exportPath.isBlank()) "${t.str("export_ok")} frpc.toml" else "${t.str("export_ok")} $exportPath",
                Toast.LENGTH_SHORT,
            ).show()
        } catch (e: Exception) {
            Toast.makeText(ctx, "Export failed", Toast.LENGTH_SHORT).show()
        }
    }

    BlueTheme {
        Scaffold(
            containerColor = C_BG,
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
            ) {
                Box(
                    modifier = Modifier
                        .layerBackdrop(liquidBackdrop)
                        .fillMaxSize(), // 页面内容为 Liquid Glass 导航提供实时背景
                ) {
                    // 页面组合一次后保活：切页只切换"是否参与布局/绘制"，
                    // 不再每次重新组合（配置页首次组合约 350ms，是切页卡顿的主因）。
                    composedTabs.forEach { page ->
                        key(page) {
                            Box(if (page == tab) Modifier.fillMaxSize() else Modifier.hiddenPage()) {
                                when (page) {
                                    0 -> HomeTab(t, FrpService.isRunning.collectAsState().value, addr, port, proxies, visitors, ctx, cfEnabled)
                                    1 -> ConfigTab(
                                        t, addr, port, tok, user, meta, proxies, visitors, cur?.name ?: "",
                                        onUpd = { a, p, tk, u, m, px ->
                                            addr = a; port = p; tok = tk; user = u; meta = m; proxies = px
                                            saveAll()
                                        },
                                        onVisUpd = { vs -> visitors = vs; saveAll() },
                                        onAddP = { editProxy = ProxyConfig(); isVisitor = false; proxyIsNew = true; showProxyDialog = true },
                                        onAddV = { editProxy = ProxyConfig(); isVisitor = true; proxyIsNew = true; showProxyDialog = true },
                                        onEditP = { p -> editProxy = p; isVisitor = false; proxyIsNew = false; showProxyDialog = true },
                                        onEditV = { v -> editProxy = v; isVisitor = true; proxyIsNew = false; showProxyDialog = true },
                                        onServer = { showServer = true },
                                    )
                                    2 -> LogTab(t, FrpService.logLines.collectAsState().value, rememberLazyListState())
                                    else -> SettingsTab(
                                        t, autoStart, { autoStart = it; saveAll() },
                                        autoStartCf, { autoStartCf = it; saveAll() },
                                        notifEnabled, { notifEnabled = it; saveAll() },
                                        lang, { lang = it; saveAll() },
                                        onAbout = { showAbout = true },
                                        cfEnabled = cfEnabled,
                                        darkTheme = darkTheme,
                                        onDarkTheme = {
                                            darkTheme = it
                                            ThemePrefs.isDark = it
                                            prefs.edit().putBoolean("dark_theme", it).apply()
                                        },
                                        onCheckUpdate = { showUpdate = true },
                                    )
                                }
                            }
                        }
                    }
                }
                // 悬浮导航叠加在内容之上（内容可滚到其下方）
                FloatingGlassBar(
                    tab = tab,
                    onTab = { tab = it },
                    items = tabItems,
                    labelOf = { key -> t.str(key) },
                    backdrop = liquidBackdrop,
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }
        }

        if (showProxyDialog) {
            ProxyDialog(
                t = t,
                isVisitor = isVisitor,
                isNew = proxyIsNew,
                initial = editProxy ?: ProxyConfig(),
                onSave = { pc ->
                    if (isVisitor) {
                        val list = visitors.toMutableList()
                        val idx = if (proxyIsNew) -1 else list.indexOfFirst { it.id == pc.id }
                        if (idx >= 0) list[idx] = pc else list.add(pc.copy(id = (list.maxOfOrNull { it.id } ?: 0) + 1))
                        visitors = list
                        saveAll()
                    } else {
                        val list = proxies.toMutableList()
                        val idx = if (proxyIsNew) -1 else list.indexOfFirst { it.id == pc.id }
                        if (idx >= 0) list[idx] = pc else list.add(pc.copy(id = (list.maxOfOrNull { it.id } ?: 0) + 1))
                        proxies = list
                        saveAll()
                    }
                    showProxyDialog = false
                    editProxy = null
                },
                onCancel = {
                    showProxyDialog = false
                    editProxy = null
                },
            )
        }

        if (showAbout) {
            AboutDialog(t, cfEnabled, onEnableCf = {
                cfEnabled = true
                prefs.edit().putBoolean("cf_enabled", true).apply()
            }) { showAbout = false }
        }

        if (showUpdate) {
            UpdateDialog(t, appVersionName(ctx)) { showUpdate = false }
        }

        if (showServer) {
            ServerDialog(
                t = t,
                servers = servers,
                currentId = currentId,
                onSwitch = { id -> switchServer(id); showServer = false },
                onNew = {
                    val newId = (servers.maxOfOrNull { it.id } ?: 0) + 1
                    val ns = ServerConfig(newId, t.str("new_server"), "", "7000", "", "", "", emptyList(), emptyList())
                    servers = servers + ns
                    prefs.edit().putString("servers", serversToJson(servers)).apply()
                    switchServer(newId)
                    showServer = false
                },
                onDelete = { id ->
                    deleteServer(id)
                },
                onRename = { id, name ->
                    servers = servers.map { if (it.id == id) it.copy(name = name) else it }
                    prefs.edit().putString("servers", serversToJson(servers)).apply()
                    val cur = servers.firstOrNull { it.id == currentId }
                    if (cur != null) {
                        addr = cur.addr; port = cur.port; tok = cur.tok; user = cur.user
                        proxies = cur.proxies; visitors = cur.visitors
                    }
                },
                onImport = {
                    importLauncher.launch(arrayOf("text/*", "application/octet-stream", "text/plain"))
                },
                onExport = { doExport() },
            )
        }

        // 导入选择弹窗：作为新服务器 / 覆盖当前
        pendingImport?.let { pi ->
            AlertDialog(
                onDismissRequest = { pendingImport = null },
                containerColor = C_SURFACE,
                titleContentColor = C_TEXT_MAIN,
                textContentColor = C_TEXT_MAIN,
                title = { Text(t.str("import")) },
                text = {
                    Column {
                        Text(
                            "${pi.addr}:${pi.port}  ·  ${pi.proxies.size} ${t.str("proxies")} / ${pi.visitors.size} ${t.str("visitors")}",
                            fontSize = 13.sp,
                            color = C_TEXT,
                        )
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = {
                                val newId = (servers.maxOfOrNull { it.id } ?: 0) + 1
                                val ns = ServerConfig(newId, pi.addr, pi.addr, pi.port, pi.tok, pi.user, pi.metadatas, pi.proxies, pi.visitors)
                                servers = servers + ns
                                prefs.edit().putString("servers", serversToJson(servers)).apply()
                                switchServer(newId)
                                pendingImport = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = C_PRIMARY, contentColor = Color.White),
                        ) {
                            Text(t.str("import_as_new"))
                        }
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = {
                                addr = pi.addr; port = pi.port; tok = pi.tok; user = pi.user; meta = pi.metadatas
                                proxies = pi.proxies; visitors = pi.visitors
                                saveAll()
                                pendingImport = null
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = C_PRIMARY),
                            border = androidx.compose.foundation.BorderStroke(1.dp, C_STROKE),
                        ) {
                            Text(t.str("import_overwrite"))
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { pendingImport = null }) {
                        Text(t.str("cancel"), color = C_TEXT)
                    }
                },
            )
        }
    }
}

// ---------- 主页 ----------

@Composable
fun HomeTab(
    t: T, running: Boolean, addr: String, port: String,
    proxies: List<ProxyConfig>, visitors: List<ProxyConfig>, ctx: Context,
    cfEnabled: Boolean = false,
) {
    val traffic by FrpService.traffic.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        // 品牌标题
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(Color.White, RoundedCornerShape(13.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(R.drawable.frpdroid_lu),
                    contentDescription = null,
                    modifier = Modifier.size(40.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(t.str("launcher"), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = C_TEXT_MAIN)
            }
        }

        // FRP 状态卡：左侧信息 + 右侧云朵底 + 圆形/云朵启停按钮
        val statusColor = if (running) C_GREEN else C_TEXT
        val statusTextColor = if (running && !ThemePrefs.isDark) Color(0xFF087443) else statusColor
        val cardShape = RoundedCornerShape(28.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(cardShape)
                .background(if (ThemePrefs.isDark) C_SURFACE.copy(alpha = 0.94f) else C_SURFACE),
        ) {
            StatusCloudBackdrop(running, Modifier.matchParentSize())
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 12.dp, top = 24.dp, bottom = 26.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .background(statusColor, CircleShape),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            t.str("frp_tunnel"),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = C_TEXT_MAIN,
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            if (running) t.str("running") else t.str("stopped"),
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (running) C_GREEN.copy(alpha = 0.14f) else C_SURFACE_2)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = statusTextColor,
                            maxLines = 1,
                        )
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = if (addr.isBlank()) t.str("address") else "$addr:$port",
                        fontSize = 20.sp,
                        lineHeight = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = C_TEXT_MAIN,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    Spacer(Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(t.str("proxies"), fontSize = 11.sp, color = C_TEXT)
                            Text(
                                proxies.size.toString(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = C_TEXT_MAIN,
                            )
                        }
                        Spacer(Modifier.width(26.dp))
                        Column {
                            Text(t.str("visitors"), fontSize = 11.sp, color = C_TEXT)
                            Text(
                                visitors.size.toString(),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = C_TEXT_MAIN,
                            )
                        }
                    }
                }

                SoftStartButton(
                    running = running,
                    startLabel = t.str("start"),
                    stopLabel = t.str("stop"),
                    onClick = {
                        if (running) {
                            ctx.startService(Intent(ctx, FrpService::class.java).setAction(FrpService.ACTION_STOP))
                        } else {
                            if (addr.isBlank()) {
                                Toast.makeText(ctx, "${t.str("address")} is empty", Toast.LENGTH_SHORT).show()
                            } else {
                                val prefs = ctx.getSharedPreferences("frp_config", Context.MODE_PRIVATE)
                                val intent = Intent(ctx, FrpService::class.java).setAction(FrpService.ACTION_START)
                                intent.putExtra("addr", addr)
                                intent.putExtra("port", (prefs.getString("port", "7000") ?: "7000").toIntOrNull() ?: 7000)
                                intent.putExtra("tok", prefs.getString("tok", "") ?: "")
                                intent.putExtra("user", prefs.getString("user", "") ?: "")
                                intent.putExtra("metadatas", prefs.getString("metadatas", "") ?: "")
                                intent.putExtra("proxies", prefs.getString("proxies", "[]") ?: "[]")
                                intent.putExtra("notif_enabled", prefs.getBoolean("notif_enabled", true))
                                intent.putExtra("notif_running", if ((prefs.getString("lang", "zh") ?: "zh") == "zh") "服务运行中" else "Service Running")
                                intent.putExtra("notif_stopped", if ((prefs.getString("lang", "zh") ?: "zh") == "zh") "已停止" else "Stopped")
                                ContextCompat.startForegroundService(ctx, intent)
                            }
                        }
                    },
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        if (cfEnabled) {
            CloudflaredCard(t, ctx)

            Spacer(Modifier.height(16.dp))
        }

        // 流量仪表
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(t.str("traffic"), fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = C_TEXT_MAIN)
            TextButton(onClick = { FrpService.resetTraffic(ctx) }) {
                Image(
                    painter = painterResource(R.drawable.ic_reset),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(t.str("reset"), fontSize = 13.sp, color = C_TEXT)
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
        ) {
            // 下载卡
            TrafficMiniCard(
                label = t.str("download"),
                icon = R.drawable.ic_download,
                color = C_PRIMARY,
                today = traffic.todayRx,
                speed = traffic.speedRx,
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(12.dp))
            // 上传卡
            TrafficMiniCard(
                label = t.str("upload"),
                icon = R.drawable.ic_upload,
                color = C_ACCENT,
                today = traffic.todayTx,
                speed = traffic.speedTx,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(Modifier.height(120.dp))
    }
}

// ---------- 首页状态卡：云朵背景 + 云朵启停按钮 ----------

/**
 * 卡片右侧大号云朵的轮廓，坐标归一化到卡片宽高（<0 / >1 表示溢出卡片，由卡片圆角裁切）。
 * 每个点都是在参考截图上取最大连通域后逐行量出的真实边界：v 为相对卡片高度，u 为相对卡片宽度。
 * 左缘在 v≈0.275 凸到 0.460、v≈0.525 凹到 0.590、v≈0.625 收腰到 0.515，
 * 随后向右下缓收，v≈0.925 处形成尾巴的颈部，底部留白。
 */
private val statusCloudOutline = listOf(
    // 左缘（自上而下）
    0.505f to -0.060f,
    0.505f to 0.050f,
    0.507f to 0.100f,
    0.497f to 0.150f,
    0.475f to 0.200f,
    0.463f to 0.250f,
    0.460f to 0.275f,
    0.465f to 0.325f,
    0.480f to 0.375f,
    0.497f to 0.425f,
    0.520f to 0.475f,
    0.590f to 0.525f,
    0.588f to 0.575f,
    0.576f to 0.600f,
    0.515f to 0.625f,
    0.531f to 0.675f,
    0.588f to 0.725f,
    0.609f to 0.775f,
    0.617f to 0.825f,
    0.641f to 0.875f,
    0.661f to 0.900f,
    0.771f to 0.925f,
    0.787f to 0.950f,
    0.807f to 0.975f,
    0.828f to 1.005f,
    // 底部尾巴与右缘（自下而上）
    0.878f to 0.975f,
    0.895f to 0.950f,
    0.988f to 0.918f,
    1.045f to 0.880f,
    1.060f to 0.600f,
    1.060f to 0.200f,
    1.020f to 0.020f,
    0.960f to -0.060f,
)

/**
 * Chaikin 切角细分：对闭合多边形反复做 1/4、3/4 切角，收敛到一条光滑曲线。
 * 相比 Catmull-Rom，它不会在凹凸反转处过冲，所以云朵的凹口不会被拉成尖角。
 */
private fun chaikinClosedPath(points: List<Pair<Float, Float>>, size: Size, iterations: Int = 3): Path {
    var pts = points.map { Offset(it.first * size.width, it.second * size.height) }
    repeat(iterations) {
        val next = ArrayList<Offset>(pts.size * 2)
        for (i in pts.indices) {
            val a = pts[i]
            val b = pts[(i + 1) % pts.size]
            next.add(Offset(a.x * 0.75f + b.x * 0.25f, a.y * 0.75f + b.y * 0.25f))
            next.add(Offset(a.x * 0.25f + b.x * 0.75f, a.y * 0.25f + b.y * 0.75f))
        }
        pts = next
    }
    val path = Path()
    if (pts.isEmpty()) return path
    path.moveTo(pts[0].x, pts[0].y)
    for (i in 1 until pts.size) path.lineTo(pts[i].x, pts[i].y)
    path.close()
    return path
}

@Composable
private fun StatusCloudBackdrop(running: Boolean, modifier: Modifier = Modifier) {
    // 参考图取色：运行中 #E3EBFA，停止 #EFEDF0
    val color by animateColorAsState(
        targetValue = when {
            ThemePrefs.isDark -> if (running) C_PRIMARY.copy(alpha = 0.20f) else C_SURFACE_2.copy(alpha = 0.62f)
            running -> Color(0xFFE3EBFA)
            else -> Color(0xFFEFEDF0)
        },
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "statusCloudColor",
    )

    Box(
        modifier = modifier.drawBehind {
            drawPath(chaikinClosedPath(statusCloudOutline, size), color)
        },
    )
}

/**
 * 云朵轮廓 r(θ) = R·(1 + amplitude·cos(lobes·θ + phase))。
 * 参数由参考截图做径向谐波分解得到：k=9 是唯一显著分量，相对振幅 0.0448、相位 ≈1.578，
 * 其余谐波都在 0.4% 以下（噪声）。[cloud] = 0 是正圆（停止态），= 1 是运行态的云朵边。
 */
private fun DrawScope.drawCloudShape(
    center: Offset,
    radius: Float,
    cloud: Float,
    color: Color,
    lobes: Int = 9,
    amplitude: Float = 0.0448f,
    phase: Float = 1.578f,
) {
    if (cloud < 0.01f) {
        drawCircle(color, radius, center)
        return
    }
    val amp = amplitude * cloud
    val samples = 360
    val path = Path()
    for (i in 0..samples) {
        val th = i * 2.0 * Math.PI / samples
        val r = radius * (1f + amp * kotlin.math.cos(lobes * th + phase).toFloat())
        val x = center.x + (kotlin.math.cos(th) * r).toFloat()
        val y = center.y + (kotlin.math.sin(th) * r).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

@Composable
private fun SoftStartButton(
    running: Boolean,
    startLabel: String,
    stopLabel: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "frpActionPress",
    )
    // 停止态正圆；运行态长出云朵边
    val cloud by animateFloatAsState(
        targetValue = if (running) 1f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "frpActionCloud",
    )
    // 实测按钮直径约为卡片宽的 0.239，取 84dp 框（云朵外凸后约 42dp 半径）
    val buttonBlue = Color(0xFF007AFF)

    Box(modifier = Modifier.size(92.dp), contentAlignment = Alignment.Center) {
        // 柔和外发光（参考图按钮下方有淡蓝色晕）
        Box(
            modifier = Modifier
                .size(88.dp)
                .offset(y = 3.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(buttonBlue.copy(alpha = 0.28f), Color.Transparent),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(84.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .drawBehind {
                    drawCloudShape(
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.minDimension / 2f,
                        cloud = cloud,
                        color = buttonBlue,
                    )
                }
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics {
                    contentDescription = if (running) stopLabel else startLabel
                },
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(
                targetState = running,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "frpActionIcon",
            ) { isRunning ->
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(30.dp),
                    tint = Color.White,
                )
            }
        }
    }
}

@Composable
private fun TrafficMiniCard(
    label: String,
    icon: Int,
    color: Color,
    today: Long,
    speed: Long,
    modifier: Modifier = Modifier,
) {
    GroupCard(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .background(color.copy(alpha = 0.15f), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(icon),
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(label, fontSize = 13.sp, color = C_TEXT)
            }
            Spacer(Modifier.height(12.dp))
            Text(formatBytes(today), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = C_TEXT_MAIN)
            Spacer(Modifier.height(2.dp))
            Text("${formatBytes(speed)}/s", fontSize = 12.sp, color = color)
        }
    }
}

@Composable
fun CloudflaredCard(t: T, ctx: Context) {
    val cfRunning by FrpService.cfRunning.collectAsState()
    val cfInfo by FrpService.cfInfo.collectAsState()
    val prefs = ctx.getSharedPreferences("frp_config", Context.MODE_PRIVATE)
    var cfToken by remember { mutableStateOf(prefs.getString("cf_token", "") ?: "") }
    // 令牌平时遮罩成一行，点一下才展开成输入框
    var editingToken by remember { mutableStateOf(false) }
    val canEditToken = !cfRunning
    LaunchedEffect(cfRunning) { if (cfRunning) editingToken = false }

    // Cloudflare 品牌橙，与 FRP 卡的品牌蓝并列但区分开
    val accent = Color(0xFFF97316)
    val cardShape = RoundedCornerShape(28.dp)
    val statusColor = if (cfRunning) C_GREEN else C_TEXT
    val statusTextColor = when {
        cfRunning && !ThemePrefs.isDark -> Color(0xFF087443)
        cfRunning -> C_GREEN
        else -> C_TEXT
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(if (ThemePrefs.isDark) C_SURFACE.copy(alpha = 0.94f) else C_SURFACE),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(statusColor, CircleShape),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        t.str("cloudflared"),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = C_TEXT_MAIN,
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        if (cfRunning) t.str("cf_connected") else t.str("cf_disconnected"),
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(if (cfRunning) C_GREEN.copy(alpha = 0.14f) else C_SURFACE_2)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = statusTextColor,
                        maxLines = 1,
                    )
                }

                Spacer(Modifier.height(12.dp))

                // 令牌：平时一行遮罩文本，点击展开输入框；两种状态高度都是 56dp，起停和编辑都不跳版
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                ) {
                    if (editingToken && canEditToken) {
                        OutlinedTextField(
                            value = cfToken,
                            onValueChange = {
                                cfToken = it
                                prefs.edit().putString("cf_token", it).apply()
                            },
                            label = { Text(t.str("cf_token"), fontSize = 12.sp) },
                            singleLine = true,
                            textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                            modifier = Modifier.fillMaxSize(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = accent,
                                unfocusedBorderColor = C_STROKE,
                                focusedLabelColor = accent,
                                cursorColor = accent,
                            ),
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .clickable { editingToken = false }
                                        .padding(3.dp),
                                    tint = accent,
                                )
                            },
                        )
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(RoundedCornerShape(4.dp))
                                .background(C_SURFACE_2.copy(alpha = if (ThemePrefs.isDark) 0.35f else 0.5f))
                                .then(
                                    if (canEditToken) Modifier.clickable { editingToken = true } else Modifier,
                                )
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    t.str("cf_token"),
                                    fontSize = 11.sp,
                                    color = C_TEXT.copy(alpha = 0.7f),
                                )
                                Text(
                                    text = if (cfToken.isBlank()) "—" else maskToken(cfToken),
                                    fontSize = 14.sp,
                                    color = if (cfToken.isBlank()) C_TEXT.copy(alpha = 0.5f) else C_TEXT_MAIN,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (canEditToken) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = accent,
                                )
                            }
                        }
                    }
                }

                // 连接器与路由统计：来自 cloudflared 自己的日志（token 模式没有本地配置文件）
                if (cfRunning) {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text(t.str("cf_conn"), fontSize = 11.sp, color = C_TEXT)
                            Text(
                                if (cfInfo.connections > 0) cfInfo.connections.toString() else "—",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = C_TEXT_MAIN,
                            )
                        }
                        Spacer(Modifier.width(26.dp))
                        Column {
                            Text(t.str("cf_route"), fontSize = 11.sp, color = C_TEXT)
                            Text(
                                if (cfInfo.routes > 0) cfInfo.routes.toString() else "—",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = C_TEXT_MAIN,
                            )
                        }
                    }
                    val detail = when {
                        cfInfo.locations.isNotEmpty() -> cfInfo.locations.joinToString(" · ")
                        cfInfo.hostnames.isNotEmpty() -> cfInfo.hostnames.take(2).joinToString(" · ")
                        else -> t.str("cf_no_info")
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = detail,
                        fontSize = 11.sp,
                        color = C_TEXT.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(Modifier.width(10.dp))

            CloudflareActionButton(
                running = cfRunning,
                accent = accent,
                startLabel = t.str("start"),
                stopLabel = t.str("stop"),
                onClick = {
                    if (cfRunning) {
                        ctx.startService(Intent(ctx, FrpService::class.java).setAction(FrpService.ACTION_STOP_CF))
                    } else {
                        if (cfToken.isBlank()) {
                            Toast.makeText(ctx, t.str("cf_token_desc"), Toast.LENGTH_SHORT).show()
                        } else {
                            val intent = Intent(ctx, FrpService::class.java).setAction(FrpService.ACTION_START_CF)
                            intent.putExtra("cf_token", cfToken)
                            intent.putExtra("notif_enabled", prefs.getBoolean("notif_enabled", true))
                            intent.putExtra("notif_running", if ((prefs.getString("lang", "zh") ?: "zh") == "zh") "Cloudflare 运行中" else "Cloudflare Running")
                            intent.putExtra("notif_stopped", if ((prefs.getString("lang", "zh") ?: "zh") == "zh") "已停止" else "Stopped")
                            ContextCompat.startForegroundService(ctx, intent)
                        }
                    }
                },
            )
        }
    }
}

/** 令牌遮罩：保留首 10 位和末 6 位，中段省略，既认得出是哪条又不会把整串 JWT 摆在界面上 */
private fun maskToken(token: String): String =
    if (token.length <= 20) token else token.take(10) + "\u2026" + token.takeLast(6)

/** Cloudflare 隧道启停圆钮：与 FRP 卡的云朵按钮同构，尺寸更小以体现次级层级 */@Composable
private fun CloudflareActionButton(
    running: Boolean,
    accent: Color,
    startLabel: String,
    stopLabel: String,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "cfActionPress",
    )

    Box(modifier = Modifier.size(76.dp), contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.26f), Color.Transparent),
                    ),
                    shape = CircleShape,
                ),
        )
        Box(
            modifier = Modifier
                .size(64.dp)
                .graphicsLayer {
                    scaleX = pressScale
                    scaleY = pressScale
                }
                .background(accent, CircleShape)
                .clickable(
                    interactionSource = interaction,
                    indication = null,
                    role = Role.Button,
                    onClick = onClick,
                )
                .semantics {
                    contentDescription = if (running) stopLabel else startLabel
                },
            contentAlignment = Alignment.Center,
        ) {
            Crossfade(
                targetState = running,
                animationSpec = tween(220, easing = FastOutSlowInEasing),
                label = "cfActionIcon",
            ) { isRunning ->
                Icon(
                    imageVector = if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = Color.White,
                )
            }
        }
    }
}

// ---------- 配置页 ----------

@Composable
fun ConfigTab(
    t: T,
    addr: String, port: String, tok: String, user: String, meta: String,
    proxies: List<ProxyConfig>, visitors: List<ProxyConfig>,
    serverName: String,
    onUpd: (String, String, String, String, String, List<ProxyConfig>) -> Unit,
    onVisUpd: (List<ProxyConfig>) -> Unit,
    onAddP: () -> Unit,
    onAddV: () -> Unit,
    onEditP: (ProxyConfig) -> Unit,
    onEditV: (ProxyConfig) -> Unit,
    onServer: () -> Unit,
) {
    var a by rememberSaveable(addr) { mutableStateOf(addr) }
    var p by rememberSaveable(port) { mutableStateOf(port) }
    var tk by rememberSaveable(tok) { mutableStateOf(tok) }
    var u by rememberSaveable(user) { mutableStateOf(user) }
    var m by rememberSaveable(meta) { mutableStateOf(meta) }
    var px by remember(proxies) { mutableStateOf(proxies) }
    var vs by remember(visitors) { mutableStateOf(visitors) }
    var seg by rememberSaveable { mutableStateOf(0) } // 0=代理 1=访问者
    val ctx = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
        ) {
            // 服务器选择卡
            GroupCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onServer),
                shape = RoundedCornerShape(18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .background(GRAD_BRAND, RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_server),
                            contentDescription = null,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(t.str("server"), fontSize = 12.sp, color = C_TEXT)
                        Text(serverName.ifBlank { t.str("select_server") }, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = C_TEXT_MAIN)
                    }
                    Image(
                        painter = painterResource(R.drawable.ic_config),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 连接信息 + 认证信息（合一卡）
            GroupCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = a,
                            onValueChange = { a = it },
                            label = { Text(t.str("address")) },
                            singleLine = true,
                            modifier = Modifier.weight(2f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = C_PRIMARY,
                                unfocusedBorderColor = C_STROKE,
                                focusedLabelColor = C_PRIMARY,
                                cursorColor = C_PRIMARY,
                            ),
                        )
                        OutlinedTextField(
                            value = p,
                            onValueChange = { if (it.length <= 6) p = it },
                            label = { Text(t.str("port")) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = C_PRIMARY,
                                unfocusedBorderColor = C_STROKE,
                                focusedLabelColor = C_PRIMARY,
                                cursorColor = C_PRIMARY,
                            ),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = tk,
                        onValueChange = { tk = it },
                        label = { Text(t.str("token_opt")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = C_PRIMARY,
                            unfocusedBorderColor = C_STROKE,
                            focusedLabelColor = C_PRIMARY,
                            cursorColor = C_PRIMARY,
                        ),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = u,
                        onValueChange = { u = it },
                        label = { Text(t.str("user_opt")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = C_PRIMARY,
                            unfocusedBorderColor = C_STROKE,
                            focusedLabelColor = C_PRIMARY,
                            cursorColor = C_PRIMARY,
                        ),
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = m,
                        onValueChange = { m = it },
                        label = { Text(t.str("metadatas")) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = C_PRIMARY,
                            unfocusedBorderColor = C_STROKE,
                            focusedLabelColor = C_PRIMARY,
                            cursorColor = C_PRIMARY,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // 保存按钮（放在代理卡片上方）
            Button(
                onClick = {
                    onUpd(a, p, tk, u, m, px)
                    Toast.makeText(ctx, t.str("saved"), Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = C_PRIMARY, contentColor = Color.White),
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_save),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(t.str("save"), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(16.dp))

            // 代理 / 访问者（合一卡，分栏切换）
            GroupCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
                Column {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SegChip(t.str("proxies"), selected = seg == 0, modifier = Modifier.weight(1f)) { seg = 0 }
                        SegChip(t.str("visitors"), selected = seg == 1, modifier = Modifier.weight(1f)) { seg = 1 }
                    }
                    Spacer(Modifier.height(12.dp))
                    if (seg == 0) {
                        if (px.isEmpty()) {
                            EmptyHint(t.str("no_proxy"), t.str("add_hint"))
                        } else {
                            px.forEach { proxy ->
                                ProxyCard(t, proxy, onEdit = { onEditP(proxy) }, onDelete = {
                                    onUpd(a, p, tk, u, m, px.filterNot { it.id == proxy.id })
                                })
                            }
                        }
                    } else {
                        if (vs.isEmpty()) {
                            EmptyHint(t.str("no_visitor"), t.str("visitor_hint"))
                        } else {
                            vs.forEach { visitor ->
                                ProxyCard(t, visitor, onEdit = { onEditV(visitor) }, onDelete = {
                                    onVisUpd(vs.filterNot { it.id == visitor.id })
                                })
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            Spacer(Modifier.height(120.dp))
        }

        // 右下角圆形悬浮添加按钮
        // 右下角水珠/气泡质感的添加按钮
        BubbleAddButton(
            onClick = { if (seg == 0) onAddP() else onAddV() },
            label = if (seg == 0) t.str("add_proxy") else t.str("add_visitor"),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(start = 20.dp, end = 20.dp, bottom = 130.dp),
        )
    }
}

/**
 * 水珠/气泡质感的添加按钮。
 * 不填底色、不描硬边：轮廓全靠「投影 + 一圈在边缘处淡出的折射带 + 高光」立起来，
 * 所以它像一滴停在卡片上的水，而不是一个色块按钮。
 */
@Composable
private fun BubbleAddButton(
    onClick: () -> Unit,
    label: String,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.88f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "bubblePress",
    )
    val tint = C_PRIMARY

    Box(
        modifier = modifier
            .size(68.dp)
            .graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            }
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = label }
            .drawBehind {
                val radius = size.minDimension / 2f
                val c = center
                val hlCenter = Offset(c.x - radius * 0.30f, c.y - radius * 0.32f)

                // 1. 投影：水珠落在卡片上的影子，偏下、很淡
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF23334D).copy(alpha = 0.24f),
                            Color(0xFF23334D).copy(alpha = 0.09f),
                            Color.Transparent,
                        ),
                        center = Offset(c.x, c.y + radius * 0.24f),
                        radius = radius * 1.04f,
                    ),
                    radius = radius * 1.04f,
                    center = Offset(c.x, c.y + radius * 0.24f),
                )

                // 2. 折射带底层：偏冷的灰蓝，给水滴一点体积感（仍然在边界前淡回 0，没有硬边）
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Transparent,
                            0.60f to Color(0xFFA9C2E4).copy(alpha = 0.08f),
                            0.85f to Color(0xFF8FAAD0).copy(alpha = 0.38f),
                            0.96f to Color(0xFF7E99C4).copy(alpha = 0.30f),
                            1.00f to Color.Transparent,
                        ),
                        center = c,
                        radius = radius,
                    ),
                    radius = radius,
                    center = c,
                )
                // 3. 折射带受光层：整体往左上偏移，于是左上亮、右下暗，
                //    这层不对称才是"像一滴水"而不是"像一圈环"的关键
                val rimCenter = Offset(c.x - radius * 0.10f, c.y - radius * 0.10f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.00f to Color.Transparent,
                            0.72f to Color.White.copy(alpha = 0.10f),
                            0.90f to Color.White.copy(alpha = 0.62f),
                            0.97f to Color.White.copy(alpha = 0.35f),
                            1.00f to Color.Transparent,
                        ),
                        center = rimCenter,
                        radius = radius * 1.02f,
                    ),
                    radius = radius * 1.02f,
                    center = rimCenter,
                )

                // 3. 主高光：左上角一团弥散的反光
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White.copy(alpha = 0.95f), Color.White.copy(alpha = 0f)),
                        center = hlCenter,
                        radius = radius * 0.52f,
                    ),
                    radius = radius * 0.52f,
                    center = hlCenter,
                )
                // 4. 次高光：水珠特征性的小亮点
                drawCircle(
                    color = Color.White.copy(alpha = 0.90f),
                    radius = radius * 0.055f,
                    center = Offset(c.x + radius * 0.06f, c.y - radius * 0.58f),
                )
                // 5. 右下角折射余晖，避免整颗珠子显得只有左上受光
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFBBD2F2).copy(alpha = 0.35f), Color.Transparent),
                        center = Offset(c.x + radius * 0.46f, c.y + radius * 0.48f),
                        radius = radius * 0.42f,
                    ),
                    radius = radius * 0.42f,
                    center = Offset(c.x + radius * 0.46f, c.y + radius * 0.48f),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = null,
            modifier = Modifier.size(26.dp),
            tint = tint,
        )
    }
}

/** 分栏切换胶囊（代理/访问者） */
@Composable
private fun SegChip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) C_PRIMARY else C_SURFACE_2, label = "seg$text")
    val fg by animateColorAsState(if (selected) Color.White else C_TEXT, label = "segFg$text")
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = fg)
    }
}

@Composable
private fun EmptyHint(title: String, hint: String) {
    GroupCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(R.drawable.ic_add),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
            )
            Spacer(Modifier.height(6.dp))
            Text(title, fontSize = 14.sp, color = C_TEXT)
            Text(hint, fontSize = 11.sp, color = C_TEXT.copy(alpha = 0.6f))
        }
    }
}

@Composable
fun ProxyCard(t: T, proxy: ProxyConfig, onEdit: () -> Unit, onDelete: () -> Unit) {
    GroupCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(proxyTypeColor(proxy.type).copy(alpha = 0.16f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                val pngRes = proxyTypeIconRes(proxy.type)
                if (pngRes != null) {
                    Image(
                        painter = painterResource(pngRes),
                        contentDescription = proxy.type,
                        modifier = Modifier.size(21.dp),
                    )
                } else {
                    Icon(
                        proxyTypeIcon(proxy.type),
                        contentDescription = proxy.type,
                        tint = proxyTypeColor(proxy.type),
                        modifier = Modifier.size(21.dp),
                    )
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(proxy.name, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = C_TEXT_MAIN)
                Text(
                    "${proxy.type}  ·  ${if (proxy.type in listOf("http", "https", "tcpmux")) proxy.customDomains.ifBlank { "-" } else "${proxy.localIP}:${proxy.localPort} → ${proxy.remotePort}"}",
                    fontSize = 11.sp,
                    color = C_TEXT,
                    maxLines = 1,
                )
            }
            IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                Image(
                    painter = painterResource(R.drawable.ic_edit),
                    contentDescription = t.str("edit_proxy"),
                    modifier = Modifier.size(17.dp),
                )
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Image(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = t.str("delete_server"),
                    modifier = Modifier.size(17.dp),
                )
            }
        }
    }
}

// ---------- 日志页 ----------

@Composable
fun LogTab(t: T, logs: List<String>, ls: LazyListState) {
    LaunchedEffect(logs.size) {
        if (logs.isNotEmpty()) {
            ls.animateScrollToItem(logs.lastIndex)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .padding(bottom = 100.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(C_SURFACE_2, RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_terminal),
                        contentDescription = null,
                        modifier = Modifier.size(17.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(t.str("output"), fontSize = 17.sp, fontWeight = FontWeight.Bold, color = C_TEXT_MAIN)
            }
            TextButton(onClick = { FrpService.clearLog() }) {
                Image(
                    painter = painterResource(R.drawable.ic_delete),
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(t.str("clear"), fontSize = 13.sp, color = C_TEXT)
            }
        }

        // 终端窗口
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(
                    if (ThemePrefs.isDark) Color(0xFF0A0F18) else Color(0xFFFFFFFF),
                    RoundedCornerShape(18.dp),
                )
                .border(
                    1.dp,
                    if (ThemePrefs.isDark) Color.Transparent else C_STROKE,
                    RoundedCornerShape(18.dp),
                )
                .clip(RoundedCornerShape(18.dp)),
        ) {
            if (logs.isEmpty()) {
                Text(
                    t.str("no_logs"),
                    fontSize = 13.sp,
                    color = C_TEXT.copy(alpha = 0.5f),
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                )
            } else {
                LazyColumn(
                    state = ls,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 120.dp),
                ) {
                    items(logs) { line ->
                        Text(
                            line,
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = if (line.startsWith("ERR")) C_RED else C_TEXT_MAIN.copy(alpha = 0.85f),
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 1.dp),
                        )
                    }
                }
            }
        }
    }
}

// ---------- 设置页 ----------

@Composable
fun SettingsTab(
    t: T,
    autoStart: Boolean, onAutoStart: (Boolean) -> Unit,
    autoStartCf: Boolean, onAutoStartCf: (Boolean) -> Unit,
    notifEnabled: Boolean, onNotifEnabled: (Boolean) -> Unit,
    lang: String, onLang: (String) -> Unit,
    onAbout: () -> Unit,
    cfEnabled: Boolean = false,
    darkTheme: Boolean = false, onDarkTheme: (Boolean) -> Unit = {},
    onCheckUpdate: () -> Unit = {},
) {
    val ctx = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        SectionHeader(t.str("settings"))
        GroupCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Column {
                SettingRow(
                    icon = R.drawable.ic_boot,
                    color = C_PRIMARY,
                    title = t.str("auto_start_frp"),
                    checked = autoStart,
                    onChecked = onAutoStart,
                )
                if (cfEnabled) {
                    Divider(color = C_STROKE.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
                    SettingRow(
                        icon = R.drawable.ic_cloudflare,
                        color = C_ACCENT,
                        title = t.str("auto_start_cf"),
                        checked = autoStartCf,
                        onChecked = onAutoStartCf,
                    )
                }
                Divider(color = C_STROKE.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
                SettingRow(
                    icon = R.drawable.ic_notif,
                    color = C_ORANGE,
                    title = t.str("notif_on"),
                    checked = notifEnabled,
                    onChecked = onNotifEnabled,
                )
                Divider(color = C_STROKE.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
                SettingRow(
                    icon = if (darkTheme) R.drawable.ic_dark else R.drawable.ic_light,
                    color = C_ACCENT,
                    title = t.str("theme"),
                    checked = darkTheme,
                    onChecked = onDarkTheme,
                )
                Divider(color = C_STROKE.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(C_SURFACE_2, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_lang),
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(t.str("language"), fontSize = 15.sp, color = C_TEXT_MAIN, modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LangChip("中文", selected = lang == "zh") { onLang("zh") }
                    LangChip("English", selected = lang == "en") { onLang("en") }
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        SectionHeader(t.str("about"))
        // 关于 + 检查更新
        GroupCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp)) {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onAbout)
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(C_SURFACE_2, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_about),
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(t.str("about"), fontSize = 15.sp, color = C_TEXT_MAIN, modifier = Modifier.weight(1f))
                    Text(appVersionName(ctx), fontSize = 14.sp, color = C_TEXT, fontWeight = FontWeight.Medium)
                }
                Divider(color = C_STROKE.copy(alpha = 0.5f), modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onCheckUpdate)
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(C_SURFACE_2, RoundedCornerShape(11.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.ic_download),
                            contentDescription = null,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(t.str("check_update"), fontSize = 15.sp, color = C_TEXT_MAIN, modifier = Modifier.weight(1f))
                }
            }
        }

        Spacer(Modifier.height(120.dp))
    }
}

@Composable
private fun SettingRow(
    icon: Int,
    color: Color,
    title: String,
    checked: Boolean,
    onChecked: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onChecked(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(color.copy(alpha = 0.15f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(icon),
                contentDescription = null,
                modifier = Modifier.size(19.dp),
            )
        }
        Spacer(Modifier.width(12.dp))
        Text(title, fontSize = 15.sp, color = C_TEXT_MAIN, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChecked)
    }
}

@Composable
private fun LangChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) C_PRIMARY else C_SURFACE_2, label = "lang")
    val fg by animateColorAsState(if (selected) Color.White else C_TEXT, label = "langFg")
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 10.dp),
    ) {
        Text(text, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = fg)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, fontSize = 14.sp, color = C_TEXT)
        Text(value, fontSize = 14.sp, color = C_TEXT_MAIN, fontWeight = FontWeight.Medium)
    }
}

// ---------- 对话框 ----------

@Composable
fun ProxyDialog(
    t: T,
    isVisitor: Boolean,
    isNew: Boolean,
    initial: ProxyConfig,
    onSave: (ProxyConfig) -> Unit,
    onCancel: () -> Unit,
) {
    var name by remember { mutableStateOf(initial.name) }
    var type by remember {
        mutableStateOf(
            if (isVisitor && initial.type !in listOf("stcp", "xtcp")) "stcp" else initial.type
        )
    }
    var localIP by remember { mutableStateOf(initial.localIP) }
    var localPort by remember { mutableStateOf(initial.localPort) }
    var remotePort by remember { mutableStateOf(initial.remotePort) }
    var customDomains by remember { mutableStateOf(initial.customDomains) }
    var multiplexer by remember { mutableStateOf(initial.multiplexer) }
    var secretKey by remember { mutableStateOf(initial.secretKey) }
    var serverName by remember { mutableStateOf(initial.serverName) }
    var bindAddr by remember { mutableStateOf(initial.bindAddr) }
    var bindPort by remember { mutableStateOf(initial.bindPort) }
    var fallbackTo by remember { mutableStateOf(initial.fallbackTo) }
    var fallbackTimeoutMs by remember { mutableStateOf(initial.fallbackTimeoutMs) }
    var keepTunnelOpen by remember { mutableStateOf(initial.keepTunnelOpen) }
    var pluginType by remember { mutableStateOf(initial.pluginType) }
    var unixPath by remember { mutableStateOf(initial.unixPath) }
    var localPath by remember { mutableStateOf(initial.localPath) }
    var stripPrefix by remember { mutableStateOf(initial.stripPrefix) }
    var httpUser by remember { mutableStateOf(initial.httpUser) }
    var httpPassword by remember { mutableStateOf(initial.httpPassword) }
    var localAddr by remember { mutableStateOf(initial.localAddr) }
    var crtPath by remember { mutableStateOf(initial.crtPath) }
    var keyPath by remember { mutableStateOf(initial.keyPath) }
    var hostHeaderRewrite by remember { mutableStateOf(initial.hostHeaderRewrite) }
    var requestHeaders by remember { mutableStateOf(initial.requestHeaders) }

    val types = if (isVisitor) listOf("stcp", "xtcp") else listOf("tcp", "udp", "http", "https", "tcpmux", "stcp", "xtcp", "unix_domain_socket")

    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = C_SURFACE,
        titleContentColor = C_TEXT_MAIN,
        textContentColor = C_TEXT_MAIN,
        title = {
            Text(
                when {
                    isNew && isVisitor -> t.str("add_visitor")
                    isNew -> t.str("add_proxy")
                    isVisitor -> t.str("edit_visitor")
                    else -> t.str("edit_proxy")
                }
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                DarkField(name, { name = it }, t.str("name"))
                Spacer(Modifier.height(10.dp))
                // 类型下拉菜单
                var typeExpanded by remember { mutableStateOf(false) }
                ExposedDropdownMenuBox(
                    expanded = typeExpanded,
                    onExpandedChange = { typeExpanded = it },
                ) {
                    OutlinedTextField(
                        value = t.str(type),
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(t.str("type")) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) },
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = C_PRIMARY,
                            unfocusedBorderColor = C_STROKE,
                            focusedLabelColor = C_PRIMARY,
                            cursorColor = C_PRIMARY,
                        ),
                    )
                    ExposedDropdownMenu(
                        expanded = typeExpanded,
                        onDismissRequest = { typeExpanded = false },
                    ) {
                        types.forEach { tp ->
                            DropdownMenuItem(
                                text = { Text(t.str(tp)) },
                                onClick = {
                                    type = tp
                                    typeExpanded = false
                                },
                            )
                        }
                    }
                }
                if (!isVisitor && type !in listOf("http", "https", "tcpmux")) {
                    Spacer(Modifier.height(10.dp))
                    DarkField(localIP, { localIP = it }, t.str("local_ip"))
                }
                if (!isVisitor && type !in listOf("http", "https", "tcpmux")) {
                    Spacer(Modifier.height(10.dp))
                    DarkField(localPort, { localPort = it }, t.str("local_port"))
                }
                if (!isVisitor && type in listOf("tcp", "udp")) {
                    Spacer(Modifier.height(10.dp))
                    DarkField(remotePort, { remotePort = it }, t.str("remote_port"))
                }
                if (!isVisitor && type in listOf("http", "https", "tcpmux")) {
                    Spacer(Modifier.height(10.dp))
                    DarkField(customDomains, { customDomains = it }, t.str("custom_domains"))
                }
                if (!isVisitor && type == "tcpmux") {
                    Spacer(Modifier.height(10.dp))
                    DarkField(multiplexer, { multiplexer = it }, t.str("multiplexer"))
                }
                if (type in listOf("stcp", "xtcp") || isVisitor) {
                    Spacer(Modifier.height(10.dp))
                    DarkField(secretKey, { secretKey = it }, t.str("secret_key"))
                }
                if (isVisitor) {
                    Spacer(Modifier.height(10.dp))
                    DarkField(serverName, { serverName = it }, t.str("server_name"))
                    Spacer(Modifier.height(10.dp))
                    DarkField(bindAddr, { bindAddr = it }, t.str("bind_addr"))
                    Spacer(Modifier.height(10.dp))
                    DarkField(bindPort, { bindPort = it }, t.str("bind_port"))
                    Spacer(Modifier.height(10.dp))
                    DarkField(fallbackTo, { fallbackTo = it }, t.str("fallback_to"))
                    Spacer(Modifier.height(10.dp))
                    DarkField(fallbackTimeoutMs, { fallbackTimeoutMs = it }, t.str("fallback_timeout"))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { keepTunnelOpen = !keepTunnelOpen }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(t.str("keep_open"), fontSize = 14.sp, color = C_TEXT_MAIN)
                        Switch(checked = keepTunnelOpen, onCheckedChange = { keepTunnelOpen = it })
                    }
                }
                if (!isVisitor) {
                    Spacer(Modifier.height(10.dp))
                    DarkField(pluginType, { pluginType = it }, t.str("plugin"))
                    when (pluginType) {
                        "static_file" -> {
                            Spacer(Modifier.height(10.dp))
                            DarkField(localPath, { localPath = it }, t.str("local_path"))
                            Spacer(Modifier.height(10.dp))
                            DarkField(stripPrefix, { stripPrefix = it }, t.str("strip_prefix"))
                            Spacer(Modifier.height(10.dp))
                            DarkField(httpUser, { httpUser = it }, t.str("http_user"))
                            Spacer(Modifier.height(10.dp))
                            DarkField(httpPassword, { httpPassword = it }, t.str("http_password"))
                        }
                        "unix_domain_socket" -> {
                            Spacer(Modifier.height(10.dp))
                            DarkField(unixPath, { unixPath = it }, t.str("unix_path"))
                        }
                        "https2http" -> {
                            Spacer(Modifier.height(10.dp))
                            DarkField(localAddr, { localAddr = it }, t.str("local_addr"))
                            Spacer(Modifier.height(10.dp))
                            DarkField(crtPath, { crtPath = it }, t.str("crt_path"))
                            Spacer(Modifier.height(10.dp))
                            DarkField(keyPath, { keyPath = it }, t.str("key_path"))
                            Spacer(Modifier.height(10.dp))
                            DarkField(hostHeaderRewrite, { hostHeaderRewrite = it }, t.str("host_rewrite"))
                            Spacer(Modifier.height(10.dp))
                            DarkField(requestHeaders, { requestHeaders = it }, t.str("req_headers"))
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        initial.copy(
                            name = name,
                            type = type,
                            localIP = localIP,
                            localPort = localPort,
                            remotePort = remotePort,
                            customDomains = customDomains,
                            multiplexer = multiplexer,
                            secretKey = secretKey,
                            serverName = serverName,
                            bindAddr = bindAddr,
                            bindPort = bindPort,
                            fallbackTo = fallbackTo,
                            fallbackTimeoutMs = fallbackTimeoutMs,
                            keepTunnelOpen = keepTunnelOpen,
                            pluginType = pluginType,
                            unixPath = unixPath,
                            localPath = localPath,
                            stripPrefix = stripPrefix,
                            httpUser = httpUser,
                            httpPassword = httpPassword,
                            localAddr = localAddr,
                            crtPath = crtPath,
                            keyPath = keyPath,
                            hostHeaderRewrite = hostHeaderRewrite,
                            requestHeaders = requestHeaders,
                            isVisitor = isVisitor,
                        )
                    )
                },
            ) {
                Text(t.str("save"), color = C_PRIMARY, fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text(t.str("cancel"), color = C_TEXT)
            }
        },
    )
}

@Composable
private fun DarkField(value: String, onChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = C_PRIMARY,
            unfocusedBorderColor = C_STROKE,
            focusedLabelColor = C_PRIMARY,
            cursorColor = C_PRIMARY,
        ),
    )
}

@Composable
fun AboutDialog(t: T, cfEnabled: Boolean, onEnableCf: () -> Unit, onDismiss: () -> Unit) {
    val ctx = LocalContext.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = C_SURFACE,
        titleContentColor = C_TEXT_MAIN,
        textContentColor = C_TEXT_MAIN,
        title = { Text(t.str("about")) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .background(Color.White, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(R.drawable.frpdroid_lu),
                            contentDescription = null,
                            modifier = Modifier.size(44.dp),
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(t.str("launcher"), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(t.str("author") + ": ", fontSize = 12.sp, color = C_TEXT)
                            Text(
                                "LINDONG",
                                fontSize = 12.sp,
                                color = C_PRIMARY,
                                fontWeight = FontWeight.SemiBold,
                                textDecoration = TextDecoration.Underline,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .clickable { UpdateChecker.openUrl(ctx, UpdateChecker.REPO_URL) }
                                    .padding(horizontal = 2.dp, vertical = 1.dp),
                            )
                        }
                    }
                }
                Spacer(Modifier.height(14.dp))
                Divider(color = C_STROKE.copy(alpha = 0.5f))
                Spacer(Modifier.height(10.dp))
                InfoRow(t.str("version"), appVersionName(ctx))
                Spacer(Modifier.height(8.dp))
                InfoRow(t.str("frp_version"), frpVersion(ctx))
                Spacer(Modifier.height(8.dp))
                // Cloudflare 启用开关：未启用显示"启用"，启用后显示版本号（无关闭按钮）
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !cfEnabled, onClick = onEnableCf)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(t.str("cf_version"), fontSize = 14.sp, color = C_TEXT)
                    Text(
                        if (cfEnabled) cloudflaredVersion(ctx) else t.str("cf_enable"),
                        fontSize = 14.sp,
                        color = if (cfEnabled) C_TEXT_MAIN else C_PRIMARY,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(t.str("ok"), color = C_PRIMARY, fontWeight = FontWeight.SemiBold)
            }
        },
    )
}

@Composable
fun ServerDialog(
    t: T,
    servers: List<ServerConfig>,
    currentId: Int,
    onSwitch: (Int) -> Unit,
    onNew: () -> Unit,
    onDelete: (Int) -> Unit,
    onRename: (Int, String) -> Unit,
    onImport: () -> Unit,
    onExport: () -> Unit,
) {
    var renameId by remember { mutableStateOf<Int?>(null) }
    var renameText by remember { mutableStateOf("") }
    Dialog(
        onDismissRequest = { },
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = C_SURFACE,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            Column(modifier = Modifier.padding(vertical = 18.dp)) {
                Text(
                    t.str("select_server"),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = C_TEXT_MAIN,
                    modifier = Modifier.padding(horizontal = 20.dp),
                )
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .verticalScroll(rememberScrollState())
                        .heightIn(max = 380.dp),
                ) {
                    servers.forEach { s ->
                        val selected = s.id == currentId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) C_PRIMARY.copy(alpha = 0.12f) else Color.Transparent)
                                .clickable { onSwitch(s.id) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.name, fontSize = 15.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal, color = C_TEXT_MAIN)
                                Text("${s.addr}:${s.port}", fontSize = 12.sp, color = C_TEXT)
                            }
                            if (selected) {
                                Text(t.str("current_server"), fontSize = 11.sp, color = C_PRIMARY)
                            }
                            IconButton(onClick = { renameId = s.id; renameText = s.name }, modifier = Modifier.size(32.dp)) {
                                Image(
                                    painter = painterResource(R.drawable.ic_modify),
                                    contentDescription = t.str("rename_server"),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                            if (servers.size > 1) {
                                IconButton(onClick = { onDelete(s.id) }, modifier = Modifier.size(32.dp)) {
                                    Image(
                                        painter = painterResource(R.drawable.ic_delete),
                                        contentDescription = t.str("delete_server"),
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                        }
                    }
                    TextButton(onClick = onNew, modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(R.drawable.ic_add),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("${t.str("new_server")}", color = C_PRIMARY)
                    }
                    Row {
                        TextButton(onClick = onImport, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = painterResource(R.drawable.ic_import),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(t.str("import"), color = C_PRIMARY)
                        }
                        TextButton(onClick = onExport, modifier = Modifier.weight(1f)) {
                            Image(
                                painter = painterResource(R.drawable.ic_export),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(t.str("export"), color = C_PRIMARY)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = { onSwitch(currentId) }) {
                        Text(t.str("ok"), color = C_PRIMARY, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
    }

    renameId?.let { id ->
        val target = servers.firstOrNull { it.id == id }
        if (target != null) {
            Dialog(
                onDismissRequest = { renameId = null },
                properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = true),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = C_SURFACE,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 40.dp),
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            t.str("rename_server"),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = C_TEXT_MAIN,
                        )
                        Spacer(Modifier.height(14.dp))
                        OutlinedTextField(
                            value = renameText,
                            onValueChange = { renameText = it },
                            label = { Text(t.str("server_label")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = C_PRIMARY,
                                unfocusedBorderColor = C_STROKE,
                                focusedLabelColor = C_PRIMARY,
                                cursorColor = C_PRIMARY,
                            ),
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(onClick = { renameId = null }) {
                                Text(t.str("cancel"), color = C_TEXT)
                            }
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = {
                                onRename(id, renameText.trim().ifBlank { target.name })
                                renameId = null
                            }) {
                                Text(t.str("ok"), color = C_PRIMARY, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }
        }
    }
}
