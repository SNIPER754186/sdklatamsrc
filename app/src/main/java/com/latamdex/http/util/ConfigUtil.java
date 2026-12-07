package com.latamdex.http.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.os.Build;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;

/**
 * @author El MAndarin Sniff
 * Project LatamSRC
 */
public class ConfigUtil {

    private final Context context;

    public static final String PASSWORD = "LatamSRC";
    public static final String passw = (new Object() {
        int gatesdevzlatamsrc;
        public String toString() {
            byte[] buf = new byte[6];
            gatesdevzlatamsrc = -1883196339;
            buf[0] = (byte) (gatesdevzlatamsrc >>> 4);
            gatesdevzlatamsrc = 1621527438;
            buf[1] = (byte) (gatesdevzlatamsrc >>> 9);
            gatesdevzlatamsrc = 778612921;
            buf[2] = (byte) (gatesdevzlatamsrc >>> 9);
            gatesdevzlatamsrc = -821374287;
            buf[3] = (byte) (gatesdevzlatamsrc >>> 3);
            gatesdevzlatamsrc = -914972505;
            buf[4] = (byte) (gatesdevzlatamsrc >>> 9);
            gatesdevzlatamsrc = 1524258024;
            buf[5] = (byte) (gatesdevzlatamsrc >>> 4);
            return new String(buf);
        }
    }.toString());

    public static final String updateamandarin = "https://raw.githubusercontent.com/gatesccn01/updateapp/main/dexgenbeta";

    private static final String CACHE_PREFS_NAME = "DecryptedConfigCache";
    private static final String KEY_CACHED_SIGNATURE = "cached_signature";
    private static final String KEY_CACHED_JSON = "cached_json";

    private static final String SERVER_FIELD_KEY = new String(Base64.decode("TGF0YW1TcmM=", 0));
    private static final String[] ENCRYPTED_SERVER_FIELDS = {
            "ServerIP",
            "ProxyIP",
            "ServerUser",
            "ServerPass",
            "Payload",
            "SNI",
            "Slowchave",
            "Nameserver",
            "Slowdns"
    };

    private static volatile JSONObject sCachedConfig = null;
    private static volatile String sCachedSignature = null;

    public ConfigUtil(Context context) {
        this.context = context.getApplicationContext();
    }

    public static boolean hasInMemoryCache() {
        return sCachedConfig != null;
    }

    public void preload() {
        getJSONConfig();
    }

    public void invalidateCache() {
        synchronized (ConfigUtil.class) {
            sCachedConfig = null;
            sCachedSignature = null;
            context.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .clear()
                    .apply();
        }
    }

    public String getVersion() {
        try {
            JSONObject json = getJSONConfig();
            return json != null ? json.optString("Version", null) : null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public String getBackgroundLink() {
        try {
            JSONObject json = getJSONConfig();
            return json != null ? json.optString("FondoLink", null) : null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String getLogoLink() {
        try {
            JSONObject json = getJSONConfig();
            return json != null ? json.optString("IconoLink", null) : null;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public String geNote() {
        try {
            JSONObject json = getJSONConfig();
            return json != null ? json.optString("ReleaseNotes", null) : null;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public JSONArray getServersArray() {
        try {
            JSONObject json = getJSONConfig();
            if (json != null) {
                return json.getJSONArray("Servers");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public JSONObject getServer(int position) {
        JSONArray servers = getServersArray();
        if (servers == null || servers.length() == 0) {
            return null;
        }
        int safePos = (position >= 0 && position < servers.length()) ? position : 0;
        return servers.optJSONObject(safePos);
    }

    public JSONArray getNetworksArray() {
        try {
            JSONObject json = getJSONConfig();
            if (json != null) {
                return json.getJSONArray("Networks");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean versionCompare(String NewVersion, String OldVersion) {
        String[] vals1 = NewVersion.split("\\.");
        String[] vals2 = OldVersion.split("\\.");
        int i = 0;

        while (i < vals1.length && i < vals2.length && vals1[i].equals(vals2[i])) {
            i++;
        }
        if (i < vals1.length && i < vals2.length) {
            int diff = Integer.valueOf(vals1[i]).compareTo(Integer.valueOf(vals2[i]));
            return Integer.signum(diff) > 0;
        }

        return Integer.signum(vals1.length - vals2.length) > 0;
    }

    private JSONObject getJSONConfig() {
        String signature = getConfigSignature();

        JSONObject memCached = sCachedConfig;
        if (memCached != null && signature.equals(sCachedSignature)) {
            return memCached;
        }

        synchronized (ConfigUtil.class) {
            if (sCachedConfig != null && signature.equals(sCachedSignature)) {
                return sCachedConfig;
            }

            SharedPreferences cachePrefs = context.getSharedPreferences(CACHE_PREFS_NAME, Context.MODE_PRIVATE);
            String savedSig = cachePrefs.getString(KEY_CACHED_SIGNATURE, null);
            if (signature.equals(savedSig)) {
                String savedJson = cachePrefs.getString(KEY_CACHED_JSON, null);
                if (savedJson != null && !savedJson.isEmpty()) {
                    try {
                        JSONObject cachedObj = new JSONObject(savedJson);
                        sCachedConfig = cachedObj;
                        sCachedSignature = signature;
                        return cachedObj;
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            try {
                String rawEncrypted;
                File file = new File(context.getFilesDir(), "Config.json");
                if (file.exists()) {
                    try (InputStream fis = new FileInputStream(file)) {
                        rawEncrypted = readStream(fis);
                    }
                } else {
                    try (InputStream assetStream = context.getAssets().open("config/config.json")) {
                        rawEncrypted = readStream(assetStream);
                    }
                }

                String json = AESCrypt.decrypt(PASSWORD, rawEncrypted);
                JSONObject root = new JSONObject(json);
                preDecryptServers(root.optJSONArray("Servers"));

                cachePrefs.edit()
                        .putString(KEY_CACHED_SIGNATURE, signature)
                        .putString(KEY_CACHED_JSON, root.toString())
                        .apply();

                sCachedConfig = root;
                sCachedSignature = signature;
                return root;
            } catch (Exception e) {
                e.printStackTrace();
            }
            return null;
        }
    }

    private void preDecryptServers(JSONArray servers) {
        if (servers == null) {
            return;
        }
        for (int i = 0; i < servers.length(); i++) {
            JSONObject server = servers.optJSONObject(i);
            if (server == null) {
                continue;
            }
            for (String field : ENCRYPTED_SERVER_FIELDS) {
                if (server.has(field)) {
                    String rawVal = server.optString(field, "");
                    if (!rawVal.isEmpty()) {
                        String decrypted = decryptServerFieldSafe(rawVal);
                        try {
                            server.put(field, decrypted);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        }
    }

    public static String decryptServerFieldSafe(String value) {
        if (value == null || value.isEmpty()) {
            return "";
        }
        try {
            return AESCrypt.decrypt(SERVER_FIELD_KEY, value);
        } catch (Exception e) {
            return value;
        }
    }

    private String getConfigSignature() {
        File file = new File(context.getFilesDir(), "Config.json");
        if (file.exists()) {
            return "file:" + file.length() + ":" + file.lastModified();
        }
        try {
            PackageInfo pinfo = context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
            long versionCode = Build.VERSION.SDK_INT >= Build.VERSION_CODES.P
                    ? pinfo.getLongVersionCode()
                    : pinfo.versionCode;
            return "asset:" + versionCode;
        } catch (Exception e) {
            return "asset:default";
        }
    }

    private String readStream(InputStream in) {
        StringBuilder sb = new StringBuilder();
        try (Reader reader = new BufferedReader(new InputStreamReader(in))) {
            char[] buff = new char[8192];
            int read;
            while ((read = reader.read(buff, 0, buff.length)) > 0) {
                sb.append(buff, 0, read);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return sb.toString();
    }
}