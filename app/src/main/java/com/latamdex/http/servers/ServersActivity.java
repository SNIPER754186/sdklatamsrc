/**
VERSIRCULO DEL DIA:

MATEO 55:56

¿No es este el hijo del carpintero? 
¿No se llama su madre María, y sus hermanos, 
Jacobo, José, Simón y Judas? 
¿No están todas sus hermanas con nosotros? 
¿De dónde, pues, tiene este todas estas cosas?


Amen.

**/


package com.latamdex.http.servers;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.dexvpn.versiondos.R;
import com.latamdex.ultrasshservice.config.Settings;
import com.latamdex.http.LatamMainActivity;
import com.latamdex.http.util.ConfigUtil;
import com.latamdex.ultrasshservice.logger.SkStatus;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class ServersActivity extends AppCompatActivity {
    private List<ServersModel> servidores;
    private RecyclerView recycler;
    private ServersAdapter adaptador;
    private ConfigUtil config;
    private Settings mConfig;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_servers);
        Toolbar mToolbar = findViewById(R.id.toolbar_main);
        setSupportActionBar(mToolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        config = new ConfigUtil(this);
        mConfig = new Settings(this);
        servidores = new ArrayList<>();

        recycler = findViewById(R.id.recycler_servers);
        adaptador = new ServersAdapter(servidores);
        adaptador.setOnItemClick(new ServersAdapter.onItemClickListener() {
            @Override
            public void onItemClick(int posicion) {
                loadServerData(posicion);
            }
        });

        recycler.setLayoutManager(new LinearLayoutManager(this));
        recycler.setAdapter(adaptador);

        cargarservers();
    }

    private void cargarservers() {
        if (ConfigUtil.hasInMemoryCache()) {
            List<ServersModel> loaded = buildServerModels();
            servidores.clear();
            servidores.addAll(loaded);
            adaptador.notifyDataSetChanged();
            return;
        }

        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    final List<ServersModel> loaded = buildServerModels();
                    if (!isFinishing() && !isDestroyed()) {
                        ServersActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                servidores.clear();
                                servidores.addAll(loaded);
                                adaptador.notifyDataSetChanged();
                            }
                        });
                    }
                } catch (final Exception e) {
                    if (!isFinishing() && !isDestroyed()) {
                        ServersActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(ServersActivity.this,
                                        "JSON Error Servers Activity: " + e.getMessage(),
                                        Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                }
            }
        }).start();
    }

    private List<ServersModel> buildServerModels() {
        List<ServersModel> loaded = new ArrayList<>();
        JSONArray serversArray = config.getServersArray();
        if (serversArray == null) {
            return loaded;
        }
        String appName = getString(R.string.app_name);
        for (int i = 0; i < serversArray.length(); i++) {
            JSONObject server = serversArray.optJSONObject(i);
            if (server == null) {
                continue;
            }
            String name = server.optString("Name", "");
            String info = server.optString("sInfo", "");
            String flag = server.optString("FLAG", "");

            ServersModel modelo = new ServersModel();
            modelo.setServerName(name);
            modelo.setServerFlag(flag);
            modelo.setServerPosicion(i);
            modelo.setServerInfo(info.isEmpty() ? appName : info);
            loaded.add(modelo);
        }
        return loaded;
    }

    private void loadServerData(int pos1) {
        try {
            JSONObject server = config.getServer(pos1);
            if (server == null) {
                return;
            }

            SharedPreferences prefs = mConfig.getPrefsPrivate();
            SharedPreferences.Editor edit = prefs.edit();

            String ssh_server = server.optString("ServerIP", "");
            String remote_proxy = server.optString("ProxyIP", "");
            String proxy_port = server.optString("ProxyPort", "");
            String ssh_port = server.optString("ServerPort", "");
            String ssl_port = server.optString("SSLPort", "");
            String payload = server.optString("Payload", "");
            String sni = server.optString("SNI", "");
            String chaveKey = server.optString("Slowchave", "");
            String serverNameKey = server.optString("Nameserver", "");
            String dnsKey = server.optString("Slowdns", "");

            if (mConfig.getUserOrHwid()) {
                String hardwareID = android.provider.Settings.Secure.getString(
                        getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);
                mConfig.setUserOrHwid(true);
                edit.putString(Settings.USUARIO_KEY, hardwareID);
                edit.putString(Settings.SENHA_KEY, ConfigUtil.passw);
            } else {
                mConfig.setUserOrHwid(false);
            }

            edit.putString(Settings.SERVIDOR_KEY, ssh_server);
            edit.putString(Settings.PROXY_IP_KEY, remote_proxy);
            edit.putString(Settings.PROXY_PORTA_KEY, proxy_port);

            boolean sslType = server.optBoolean("isSSL", false);
            boolean sslpayload = server.optBoolean("isPayloadSSL", false);
            boolean inject = server.optBoolean("isInject", false);
            boolean direct = server.optBoolean("isDirect", false);
            boolean slow = server.optBoolean("isSlow", false);

            // SSH DIRECT
            if (direct) {
                edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, false);
                edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);
                edit.putString(Settings.SERVIDOR_KEY, ssh_server);
                edit.putString(Settings.SERVIDOR_PORTA_KEY, ssh_port);
                edit.putString(Settings.PROXY_IP_KEY, remote_proxy);
                edit.putString(Settings.PROXY_PORTA_KEY, proxy_port);
                edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payload);
            }

            // SSH PROXY
            if (inject) {
                edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, false);
                edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_PROXY);
                edit.putString(Settings.SERVIDOR_KEY, ssh_server);
                edit.putString(Settings.SERVIDOR_PORTA_KEY, ssh_port);
                edit.putString(Settings.PROXY_IP_KEY, remote_proxy);
                edit.putString(Settings.PROXY_PORTA_KEY, proxy_port);
                edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payload);
            }

            // SSH SSL
            if (sslType) {
                edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true);
                edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_SSL);
                edit.putString(Settings.SERVIDOR_KEY, ssh_server);
                edit.putString(Settings.SERVIDOR_PORTA_KEY, ssl_port);
                edit.putString(Settings.PROXY_IP_KEY, remote_proxy);
                edit.putString(Settings.PROXY_PORTA_KEY, proxy_port);
                edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payload);
                edit.putString(Settings.CUSTOM_SNI, sni);
            }

            // SSL PAYLOAD
            if (sslpayload) {
                edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, false);
                edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_PAY_SSL);
                edit.putString(Settings.SERVIDOR_KEY, ssh_server);
                edit.putString(Settings.SERVIDOR_PORTA_KEY, ssl_port);
                edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payload);
                edit.putString(Settings.CUSTOM_SNI, sni);
            }

            // SLOW DIRECT
            if (slow) {
                edit.putString(Settings.CHAVE_KEY, chaveKey);
                edit.putString(Settings.NAMESERVER_KEY, serverNameKey);
                edit.putString(Settings.DNS_KEY, dnsKey);
                edit.putString(Settings.SERVIDOR_KEY, ssh_server);
                edit.putString(Settings.SERVIDOR_PORTA_KEY, ssh_port);
                edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true);
                edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SLOWDNS);
            }

            edit.putInt("LastSelectedServer", pos1);
            edit.apply();

            LatamMainActivity.updateMainViews(getApplicationContext());
            finish();
        } catch (Exception e) {
            SkStatus.logInfo(e.getMessage());
        }
    }
}
