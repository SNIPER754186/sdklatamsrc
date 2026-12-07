package com.latamdex.http.servers;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.dexvpn.versiondos.R;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class ServersViewHolder extends RecyclerView.ViewHolder {
    private static final Map<String, Drawable> FLAG_CACHE = new HashMap<>();

    private final TextView servername;
    private final TextView serverinfo;
    private final ImageView servericon;
    private final Context context;
    private ServersModel modelo;

    public ServersViewHolder(@NonNull View view, final ServersAdapter.onItemClickListener listener) {
        super(view);
        context = view.getContext();
        servername = view.findViewById(R.id.servers_name);
        serverinfo = view.findViewById(R.id.servers_info);
        servericon = view.findViewById(R.id.servers_image);

        view.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (modelo != null && listener != null) {
                    listener.onItemClick(modelo.getServerPosicion());
                }
            }
        });
    }

    public void bind(ServersModel server) {
        modelo = server;
        servername.setText(server.getServerName());
        serverinfo.setText(server.getServerInfo());
        try {
            setImagen(servericon, server.getServerFlag());
        } catch (Exception e) {
            servericon.setImageResource(R.drawable.ic_launcher);
        }
    }

    public void setImagen(ImageView im, String nameo) throws Exception {
        Drawable cached = FLAG_CACHE.get(nameo);
        if (cached != null) {
            im.setImageDrawable(cached);
            return;
        }
        try (InputStream inputStream = context.getAssets().open("flags/" + nameo + ".png")) {
            Drawable drawable = Drawable.createFromStream(inputStream, nameo + ".png");
            if (drawable != null) {
                FLAG_CACHE.put(nameo, drawable);
                im.setImageDrawable(drawable);
            } else {
                im.setImageResource(R.drawable.ic_launcher);
            }
        }
    }
}
