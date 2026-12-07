# SDK LatamSRC VPN (`service` / JitPack AAR)

Librería Android multiprotocolo para túneles VPN (**SSH Direct**, **SSH + Proxy**, **SSH + SSL/TLS**, **SSL + Payload**, **SlowDNS**, **UDP Hysteria** y **V2Ray VMess/VLESS**) con soporte para Android 5.0+ hasta Android 15 (API 35/36).

---

## 1. Instalación

### `settings.gradle.kts`
Agrega JitPack en `dependencyResolutionManagement`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### `app/build.gradle.kts`
Importa la librería compilada desde JitPack (o usa el módulo local `:service` en desarrollo):

```kotlin
dependencies {
    // En producción (JitPack)
    implementation("com.github.SNIPER754186:sdklatamsrc:1.0.4")

    // En desarrollo local (alternativa)
    // implementation(project(":service"))
}
```

Además, asegúrate de habilitar `useLegacyPackaging = true` para las librerías nativas (`libv2ray.so`, `libtun2socks.so`, etc.):

```kotlin
android {
    packaging {
        jniLibs {
            useLegacyPackaging = true
        }
    }
}
```

---

## 2. Permisos e Inicialización

### `AndroidManifest.xml`
Declara los permisos requeridos en tu módulo `app` (el AAR fusiona automáticamente `SocksHttpService`, `TunnelVpnService`, `V2Service`, `LaunchVpn` y `MainReceiver`):

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_SPECIAL_USE" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
```

En Android 13+ (API 33+), solicita `Manifest.permission.POST_NOTIFICATIONS` en tiempo de ejecución desde tu Activity principal para que la notificación persistente del servicio VPN sea visible.

### Clase `Application` (`SocksHttpCore` + `V2Tunnel`)
Inicializa el core del servicio y los assets de V2Ray (`geosite.dat` / `geoip.dat`) en `onCreate()`:

```java
import com.latamdex.ultrasshservice.SocksHttpCore;
import com.latamdex.ultrasshservice.tunnel.V2Tunnel;

public class MyApplication extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SocksHttpCore.init(this, MainActivity.class, SettingsActivity.class);
        V2Tunnel.init(this, R.drawable.ic_launcher, getString(R.string.app_name));
    }
}
```

---

## 3. Tipos de Túnel Soportados (`SettingsConstants`)

El modo activo se controla mediante `Settings.TUNNELTYPE_KEY` en `mConfig.getPrefsPrivate()`:

| Constante | Valor `int` | Protocolo / Descripción |
| :--- | :---: | :--- |
| `Settings.bTUNNEL_TYPE_SSH_DIRECT` | `1` | **SSH Directo** (con payload opcional o default) |
| `Settings.bTUNNEL_TYPE_SSH_PROXY` | `2` | **SSH + HTTP Proxy** (Host/Puerto Proxy + Payload) |
| `Settings.bTUNNEL_TYPE_SSH_SSL` | `3` | **SSH + SSL/TLS (SNI)** |
| `Settings.bTUNNEL_TYPE_PAY_SSL` | `4` | **SSL + Payload (WebSocket/HTTP sobre TLS)** |
| `Settings.bTUNNEL_TYPE_SLOWDNS` | `5` | **SlowDNS** (DNSTT con clave pública y nameserver) |
| `Settings.bTUNNEL_TYPE_UDP` | `6` | **UDP (Hysteria)** |
| `Settings.bTUNNEL_TYPE_V2RAY` | `7` | **V2Ray / Xray** (Full JSON: VMess, VLESS, Trojan, etc.) |

---

## 4. Claves de Configuración (`Settings` / `SecurePreferences`)

Todas las credenciales y parámetros del servidor se leen desde `Settings.getPrefsPrivate()`:

### Generales y SSH / Proxy / SSL
- `Settings.TUNNELTYPE_KEY` (`int`): Modo del túnel (`1` a `7`).
- `Settings.SERVIDOR_KEY` (`String`): IP o dominio del servidor SSH / V2Ray.
- `Settings.SERVIDOR_PORTA_KEY` (`String`): Puerto del servidor (`"22"`, `"443"`, etc.).
- `Settings.USUARIO_KEY` (`String`): Usuario SSH.
- `Settings.SENHA_KEY` (`String`): Contraseña SSH.
- `Settings.PROXY_IP_KEY` (`String`): IP o host del Proxy HTTP.
- `Settings.PROXY_PORTA_KEY` (`String`): Puerto del Proxy HTTP (`"80"`, `"8080"`, etc.).
- `Settings.CUSTOM_PAYLOAD_KEY` (`String`): Payload HTTP/WebSocket personalizado.
- `Settings.PROXY_USAR_DEFAULT_PAYLOAD` (`boolean`): `true` para usar payload por defecto; `false` para usar `CUSTOM_PAYLOAD_KEY`.
- `Settings.CUSTOM_SNI` (`String`): SNI para modos SSL/TLS (`bTUNNEL_TYPE_SSH_SSL` y `bTUNNEL_TYPE_PAY_SSL`).
- `Settings.PORTA_LOCAL_KEY` (`String`): Puerto SOCKS5 local (por defecto `"1080"`).

### SlowDNS
- `Settings.CHAVE_KEY` (`String`): Public Key del servidor SlowDNS.
- `Settings.NAMESERVER_KEY` (`String`): Dominio Nameserver (NS).
- `Settings.DNS_KEY` (`String`): IP DNS resolver (ej. `"1.1.1.1"` o `"8.8.8.8"`).

### UDP (Hysteria)
- `Settings.UDP_SERVER` (`String`): Host o IP del servidor UDP.
- `Settings.UDP_AUTH` (`String`): Token/contraseña de autenticación UDP.
- `Settings.UDP_OBFS` (`String`): Clave de ofuscación (`obfs`), opcional.
- `Settings.UDP_BUFFER` (`String`): Tamaño de buffer (ej. `"2500"`).
- `Settings.UDP_DOWN` (`String`): Velocidad de bajada Mbps (ej. `"100"`).
- `Settings.UDP_UP` (`String`): Velocidad de subida Mbps (ej. `"50"`).

### V2Ray (VMess / VLESS)
- `Settings.V2RAY_JSON` (`String`): Configuración **Full JSON** de V2Ray/Xray (debe incluir `inbounds` SOCKS/HTTP y `outbounds[0].settings.vnext` para que `V2Utilities.parseV2rayJsonFile` extraiga dirección, puerto y puertos locales).

> **Importante:** Usa siempre `edit.commit()` (escritura síncrona) antes de lanzar `LaunchVpn` para garantizar que `SocksHttpService` y `TunnelManagerThread` lean inmediatamente la configuración actualizada.

---

## 5. Ejemplo Completo de `loadServerData()`

```java
private void loadServerData(JSONObject server) {
    Settings mConfig = new Settings(this);
    SharedPreferences prefs = mConfig.getPrefsPrivate();
    SharedPreferences.Editor edit = prefs.edit();

    String sshServer = server.optString("ServerIP", "");
    String sshPort = server.optString("ServerPort", "22");
    String sslPort = server.optString("SSLPort", "443");
    String proxyIp = server.optString("ProxyIP", "");
    String proxyPort = server.optString("ProxyPort", "80");
    String payload = server.optString("Payload", "");
    String sni = server.optString("SNI", "");
    String user = server.optString("ServerUser", "");
    String pass = server.optString("ServerPass", "");

    edit.putString(Settings.USUARIO_KEY, user);
    edit.putString(Settings.SENHA_KEY, pass);

    if (server.optBoolean("isDirect", false)) {
        // 1. SSH Directo
        edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);
        edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, payload.isEmpty());
        edit.putString(Settings.SERVIDOR_KEY, sshServer);
        edit.putString(Settings.SERVIDOR_PORTA_KEY, sshPort);
        edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payload);

    } else if (server.optBoolean("isInject", false)) {
        // 2. SSH + Proxy
        edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_PROXY);
        edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, payload.isEmpty());
        edit.putString(Settings.SERVIDOR_KEY, sshServer);
        edit.putString(Settings.SERVIDOR_PORTA_KEY, sshPort);
        edit.putString(Settings.PROXY_IP_KEY, proxyIp);
        edit.putString(Settings.PROXY_PORTA_KEY, proxyPort);
        edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payload);

    } else if (server.optBoolean("isSSL", false)) {
        // 3. SSH + SSL (SNI)
        edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_SSL);
        edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true);
        edit.putString(Settings.SERVIDOR_KEY, sshServer);
        edit.putString(Settings.SERVIDOR_PORTA_KEY, sslPort);
        edit.putString(Settings.CUSTOM_SNI, sni);

    } else if (server.optBoolean("isPayloadSSL", false)) {
        // 4. SSL + Payload
        edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_PAY_SSL);
        edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, payload.isEmpty());
        edit.putString(Settings.SERVIDOR_KEY, sshServer);
        edit.putString(Settings.SERVIDOR_PORTA_KEY, sslPort);
        edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payload);
        edit.putString(Settings.CUSTOM_SNI, sni);

    } else if (server.optBoolean("isSlow", false)) {
        // 5. SlowDNS
        edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SLOWDNS);
        edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true);
        edit.putString(Settings.SERVIDOR_KEY, sshServer);
        edit.putString(Settings.SERVIDOR_PORTA_KEY, sshPort);
        edit.putString(Settings.CHAVE_KEY, server.optString("Slowchave", ""));
        edit.putString(Settings.NAMESERVER_KEY, server.optString("Nameserver", ""));
        edit.putString(Settings.DNS_KEY, server.optString("Slowdns", "1.1.1.1"));

    } else if (server.optBoolean("isudp", false)) {
        // 6. UDP Hysteria
        edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_UDP);
        edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true);
        edit.putString(Settings.UDP_SERVER, server.optString("udpserver", ""));
        edit.putString(Settings.UDP_AUTH, server.optString("udpauth", ""));
        edit.putString(Settings.UDP_OBFS, server.optString("udpobfs", ""));
        edit.putString(Settings.UDP_BUFFER, server.optString("udpbuffer", "2500"));
        edit.putString(Settings.UDP_DOWN, server.optString("udpdown", "100"));
        edit.putString(Settings.UDP_UP, server.optString("udpup", "50"));

    } else if (server.optBoolean("iv2ray", false)) {
        // 7. V2Ray (VMess / VLESS Full JSON)
        edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_V2RAY);
        edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true);
        edit.putString(Settings.V2RAY_JSON, server.optString("v2rayJson", ""));
    }

    edit.commit();
}
```

---

## 6. Botón Conectar / Desconectar y Escucha de Estado (`SkStatus`)

Implementa `SkStatus.StateListener` en tu `Activity`:

```java
public class MainActivity extends AppCompatActivity implements SkStatus.StateListener {

    private Button btnConnect;
    private Settings mConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        mConfig = new Settings(this);
        btnConnect = findViewById(R.id.btnConnect);

        btnConnect.setOnClickListener(v -> startOrStopTunnel());
    }

    private void startOrStopTunnel() {
        if (SkStatus.isTunnelActive()) {
            // Desconectar VPN
            TunnelManagerHelper.stopSocksHttp(this);
        } else {
            // Conectar VPN (solicita permiso VpnService automáticamente)
            Intent intent = new Intent(this, LaunchVpn.class);
            intent.setAction(Intent.ACTION_MAIN);
            if (mConfig.getHideLog()) {
                intent.putExtra(LaunchVpn.EXTRA_HIDELOG, true);
            }
            startActivity(intent);
        }
    }

    @Override
    public void updateState(String state, String logMessage, int localizedResId, ConnectionStatus level, Intent intent) {
        runOnUiThread(() -> {
            if (SkStatus.isTunnelActive()) {
                btnConnect.setText("Desconectar");
            } else {
                btnConnect.setText("Conectar");
            }

            if (SkStatus.SSH_CONECTADO.equals(state)) {
                // Túnel conectado y activo
            } else if (SkStatus.SSH_DESCONECTADO.equals(state)) {
                // Túnel detenido
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        SkStatus.addStateListener(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        SkStatus.removeStateListener(this);
    }
}
```

### Lectura rápida de estado y tráfico
- **Estado activo:** `SkStatus.isTunnelActive()` o `TunnelUtils.isActiveVpn(context)`.
- **Último estado:** `SkStatus.getLastState()` (`SSH_INICIANDO`, `SSH_CONECTANDO`, `SSH_CONECTADO`, `SSH_RECONECTANDO`, `SSH_PARANDO`, `SSH_DESCONECTADO`).
- **Estadísticas de red:** `StatisticGraphData.getStatisticData().getDataTransferStats()` (`getTotalBytesReceived()`, `getTotalBytesSent()`).

---

## 7. Notificación del Servicio y Botones de Acción

El servicio `SocksHttpService` gestiona automáticamente la notificación en primer plano (`FOREGROUND_SERVICE_TYPE_SPECIAL_USE`) y actualiza el título según `Settings.TUNNELTYPE_KEY`:
- **Modo `1` (`SSH_DIRECT`):** `"Conexión Directa"`
- **Modo `2` (`SSH_PROXY`):** `"Conexión segura (SSH)"`
- **Modo `3` (`SSH_SSL`):** `"Conexión segura (SSL)"`
- **Modo `4` (`PAY_SSL`):** `"Conexión segura (SSL + PAY)"`
- **Modo `5` (`SLOWDNS`):** `"Conexión segura (SSH + SlowDNS)"`
- **Modo `6` (`UDP`):** `"Conexión segura (UDP)"`
- **Modo `7` (`V2RAY`):** `"Conexión segura (V2Ray)"`

La notificación incluye dos botones manejados por `MainReceiver`:
1. **`Reconectar` (`MainReceiver.ACTION_SERVICE_RESTART`)**: Llama a `TunnelManagerThread.reconnectSSH()`, que detecta el modo activo (SSH, UDP o V2Ray), detiene la sesión previa limpiamente y vuelve a iniciar con los datos guardados en `Settings.getPrefsPrivate()` (o reinicia `SocksHttpService` si el servicio ya no estaba registrado).
2. **`Desconectar` (`MainReceiver.ACTION_SERVICE_STOP`)**: Ejecuta `TunnelManagerHelper.stopSocksHttp(context)` deteniendo SSH, UDP, V2Ray y el servicio VPN.
