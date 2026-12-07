package com.latamdex.ultrasshservice;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ServiceInfo;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.content.SharedPreferences;
import android.os.PowerManager;
import androidx.annotation.RequiresApi;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import android.util.Log;
import com.latamdex.ultrasshservice.tunnel.TunnelUtils;
import com.latamdex.ultrasshservice.aidl.IUltraSSHServiceInternal;
import com.latamdex.ultrasshservice.config.Settings;
import com.latamdex.ultrasshservice.logger.ConnectionStatus;
import com.latamdex.ultrasshservice.logger.SkStatus;
import com.latamdex.ultrasshservice.tunnel.TunnelManagerThread;
import com.latamdex.ultrasshservice.tunnel.DNSTunnelThread;
import com.latamdex.ultrasshservice.util.DummyActivity;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import android.telephony.TelephonyManager;
import java.util.Date;

public class SocksHttpService extends Service
implements SkStatus.StateListener
{
	private static final String TAG = SocksHttpService.class.getSimpleName();
	public static final String START_SERVICE = "com.romz.ghost:startTunnel";

	private static final int PRIORITY_MIN = -2;
	private static final int PRIORITY_DEFAULT = 0;
	private static final int PRIORITY_MAX = 2;
	public static Settings mPrefs;

	private NotificationManager mNotificationManager;
	public static boolean isRunning = false;
	private Handler mHandler;
	private Thread mTunnelThread;
	private TunnelManagerThread mTunnelManager;
	private ConnectivityManager connMgr;
	private PowerManager.WakeLock wakeLock;
	private DNSTunnelThread mDnsThread;
	public static SharedPreferences getSharedPrefs() {
		return null;
	}
	private final IBinder mBinder = (IBinder) new IUltraSSHServiceInternal.Stub() {

		@Override
		public void stopVPN() {
			SocksHttpService.this.stopTunnel();
		}

	};

	@Override
	public void onCreate()
	{
		Log.i(TAG, "onCreate");

		super.onCreate();

		wakeLock = ((PowerManager)getSystemService(Context.POWER_SERVICE)).newWakeLock(1, "ROMZVPN::WakelockService");

		mPrefs = new Settings(this);
		mHandler = new Handler();

		connMgr = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
		mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

	}


	@Override
	public int onStartCommand(Intent intent, int flags, int startId)
	{
		Log.i(TAG, "onStartCommand");

		startTunnelBroadcast();

		SkStatus.addStateListener(this);

		if (intent != null && START_SERVICE.equals(intent.getAction()))
			return START_NOT_STICKY;

		String stateMsg = getString(SkStatus.getLocalizedState(SkStatus.getLastState()));
		showNotification(stateMsg, NOTIFICATION_CHANNEL_NEWSTATUS_ID, 0, ConnectionStatus.LEVEL_START, null);


		new Thread(new Runnable() {
				@Override
				public void run() {
					startTunnel();
				}
			}).start();

		//return Service.START_STICKY;
		return Service.START_NOT_STICKY;

	}



	/**
	 * Tunnel
	 */



	public synchronized void startTunnel() {


		TelephonyManager telephonyManager = ((TelephonyManager) getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE));
		String simOperatorName = telephonyManager.getSimOperatorName();
		String RegionSim = telephonyManager.getSimCountryIso();


		SkStatus.updateStateString(SkStatus.SSH_INICIANDO, getString(R.string.starting_service_ssh));

		networkStateChange(this, true);

		SkStatus.logInfo("<strong>" + "Desarrollador" + "</strong> " + "<font color='#C48300'>LatamSRC</font>");
		SkStatus.logInfo(String.format("IP Local: %s", getIpPublic()));
		SkStatus.logInfo(String.format("Operadora: " + "<strong>" + simOperatorName + " (" + RegionSim.toUpperCase() + ")" + "</strong>"));

		try {
			SharedPreferences prefs = mPrefs.getPrefsPrivate();
			int tunnelType = prefs.getInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);

			if (tunnelType == Settings.bTUNNEL_TYPE_SLOWDNS) {
				mPrefs.setBypass(true);
				mDnsThread = new DNSTunnelThread(this);
				mDnsThread.start();

			}
			mTunnelManager = new TunnelManagerThread(mHandler, this);
			mTunnelManager.setOnStopClienteListener(new TunnelManagerThread.OnStopCliente() {
					@Override
					public void onStop() {
						endTunnelService();
					}
				});

			mTunnelThread = new Thread(mTunnelManager);
			mTunnelThread.start();
			if(mPrefs.getWakelock()){
				wakeLock.acquire();

				SkStatus.logInfo("Wakelock On 📱 ✔️️");

			}
			SkStatus.logInfo("started Tunnel Thread");

		} catch(Exception e) {
			SkStatus.logException(e);
			endTunnelService();
		}
	}

	public synchronized void stopTunnel() {
		SharedPreferences prefs = mPrefs.getPrefsPrivate();
		int tunnelType = prefs.getInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);

		if (tunnelType == Settings.bTUNNEL_TYPE_SLOWDNS) {
			mPrefs.setBypass(false);
			if (mDnsThread != null) {
				mDnsThread.interrupt();
			}
			mDnsThread = null;
		}
		if (mTunnelManager != null) {
			mTunnelManager.stopAll();

			networkStateChange(this, true);

			if (mTunnelThread != null) {

				mTunnelThread.interrupt();
				if(mPrefs.getWakelock()){
					wakeLock.release();

					SkStatus.logInfo("Wakelock OFF 📱 ✔️️");

				}
				SkStatus.logInfo("stopped Tunnel Thread");
			}

			mTunnelManager = null;
		}
	}

	protected String getIpPublic() {

		final android.net.NetworkInfo network = connMgr
			.getActiveNetworkInfo();

		if (network != null && network.isConnectedOrConnecting()) {
			return TunnelUtils.getLocalIpAddress();
		}
		else {
			return "No disponible";
		}
	}



	@Override
	public IBinder onBind(Intent intent) {
		return mBinder;
	}

	@Override
	public void onDestroy()
	{
		Log.i(TAG, "onDestroy");

		super.onDestroy();

		stopTunnel();

		stopTunnelBroadcast();

		SkStatus.removeStateListener(this);
	}

	@Override
	public void onTaskRemoved(Intent rootIntent){
		Log.d(TAG,"task removed");
		Intent intent = new Intent(this, DummyActivity.class);
		intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		startActivity(intent);
	}

	/* (non-Javadoc)
	 * @see android.app.Service#onLowMemory()
	 */
	@Override
	public void onLowMemory() {
		super.onLowMemory();

		SkStatus.logWarning("Advertencia de poca memoria !");
	}

	public void endTunnelService() {
		mHandler.post(new Runnable() {
				@Override
				public void run() {
					stopForeground(true);

					stopSelf();
					SkStatus.removeStateListener(SocksHttpService.this);
				}
			});
	}


	/**
	 * Notificação
	 */

	public static final String NOTIFICATION_CHANNEL_BG_ID = "openvpn_bg";
	public static final String NOTIFICATION_CHANNEL_NEWSTATUS_ID = "openvpn_newstat";
	public static final String NOTIFICATION_CHANNEL_USERREQ_ID = "openvpn_userreq";


	private String type = "Conexión Directa";
	private Notification.Builder mNotifyBuilder = null;
	private String lastChannel;

	private void showNotification(final String msg, final String channel,long when, final ConnectionStatus status, Intent intent) {
		SharedPreferences prefs = mPrefs.getPrefsPrivate();
		int icon = getIconByConnectionStatus(status);
		int tunnelType = prefs.getInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);
		if (tunnelType == Settings.bTUNNEL_TYPE_SSH_PROXY) {
			type = "Conexión segura (SSH)";
		} else if (tunnelType == Settings.bTUNNEL_TYPE_SSH_SSL) {
			type = "Conexión segura (SSL)";
		} else if (tunnelType == Settings.bTUNNEL_TYPE_PAY_SSL) {
			type = "Conexión segura (SSL + PAY)";
		} else if (tunnelType == Settings.bTUNNEL_TYPE_SLOWDNS) {
			type = "Conexión segura (SSH + SlowDNS)";
		} else if (tunnelType == Settings.bTUNNEL_TYPE_UDP) {
			type = "Conexión segura (UDP)";
		} else if (tunnelType == Settings.bTUNNEL_TYPE_V2RAY) {
			type = "Conexión segura (V2Ray)";
		} else {
			type = "Conexión Directa";
		}
		if (mNotifyBuilder == null) {
			//mNotificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);

			mNotifyBuilder = new Notification.Builder(this)
				.setContentTitle(type)
				.setOnlyAlertOnce(true)
				.setOngoing(true)
				.setWhen(new Date().getTime());
			// Try to set the priority available since API 16 (Jellybean)
			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
				addVpnActionsToNotification(mNotifyBuilder);
			}

			if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP)
				lpNotificationExtras(mNotifyBuilder, Notification.CATEGORY_SERVICE);
		}

		int priority = PRIORITY_DEFAULT;
		if (channel.equals(NOTIFICATION_CHANNEL_BG_ID))
			priority = PRIORITY_MIN;
		else if (channel.equals(NOTIFICATION_CHANNEL_USERREQ_ID))
			priority = PRIORITY_MAX;

		mNotifyBuilder.setSmallIcon(icon);
		mNotifyBuilder.setContentTitle(type);
		mNotifyBuilder.setContentText(msg);
		//mNotifyBuilder.setStyle(bigText);
		if (status == ConnectionStatus.LEVEL_WAITING_FOR_USER_INPUT) {
			PendingIntent pIntent = PendingIntent.getActivity(this, 0, intent, PendingIntent.FLAG_IMMUTABLE);
			mNotifyBuilder.setContentIntent(pIntent);
		}
		else {
			mNotifyBuilder.setContentIntent(getGraphPendingIntent(this));
		}

		if (when != 0)
			mNotifyBuilder.setWhen(when);

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN) {
			jbNotificationExtras(priority, mNotifyBuilder);
		}

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			//noinspection NewApi
			mNotifyBuilder.setChannelId(channel);
		}

		String tickerText = msg;
		if (tickerText != null && !tickerText.equals(""))
			mNotifyBuilder.setTicker(tickerText);

		Notification notification = mNotifyBuilder.build();

		int notificationId = channel.hashCode();

		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
			startForeground(notificationId, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
		} else {
			startForeground(notificationId, notification);
		}

		mNotificationManager.notify(notificationId, notification);

		if (lastChannel != null && !channel.equals(lastChannel)) {
			// Cancel old notification
			mNotificationManager.cancel(lastChannel.hashCode());
		}
		lastChannel = channel;

		/*    new Timer().schedule(new TimerTask(){
		 @Override
		 public void run(){
		 mHandler.post(new Runnable() {
		 @Override
		 public void run() {
		 update_notification_event(msg,channel,status);
		 }
		 });
		 }
		 }, 0,1000);*/

	}

	@TargetApi(Build.VERSION_CODES.LOLLIPOP)
	private void lpNotificationExtras(Notification.Builder nbuilder, String category) {
		nbuilder.setCategory(category);
		nbuilder.setLocalOnly(true);
	}

	@TargetApi(Build.VERSION_CODES.JELLY_BEAN)
	private void jbNotificationExtras(int priority,
									  Notification.Builder nbuilder) {
		try {
			if (priority != 0) {
				Method setpriority = nbuilder.getClass().getMethod("setPriority", int.class);
				setpriority.invoke(nbuilder, priority);

				Method setUsesChronometer = nbuilder.getClass().getMethod("setUsesChronometer", boolean.class);
				setUsesChronometer.invoke(nbuilder, true);
			}


			//ignore exception
		} catch (NoSuchMethodException | IllegalArgumentException |
        InvocationTargetException | IllegalAccessException e) {
			SkStatus.logException(e);
		}
	}

	@RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
	private void addVpnActionsToNotification(Notification.Builder nbuilder) {

		Intent reconnectVPN = new Intent(this, MainReceiver.class);
		reconnectVPN.setAction(MainReceiver.ACTION_SERVICE_RESTART);
		PendingIntent reconnectPendingIntent = PendingIntent.getBroadcast(this, 0, reconnectVPN, PendingIntent.FLAG_IMMUTABLE);

		nbuilder.addAction(R.drawable.ic_autorenew_black_24dp,
						   getString(R.string.reconnect), reconnectPendingIntent);

		Intent disconnectVPN = new Intent(this, MainReceiver.class);
		disconnectVPN.setAction(MainReceiver.ACTION_SERVICE_STOP);
		PendingIntent disconnectPendingIntent = PendingIntent.getBroadcast(this, 0, disconnectVPN, PendingIntent.FLAG_IMMUTABLE);

		nbuilder.addAction(R.drawable.ic_power_settings_new_black_24dp,
						   getString(R.string.stop), disconnectPendingIntent);
	}

	private int getIconByConnectionStatus(ConnectionStatus level) {
		switch (level) {
			case LEVEL_CONNECTED:
				return R.drawable.ic_cloud_black_24dp;
			case LEVEL_AUTH_FAILED:
			case LEVEL_NONETWORK:
			case LEVEL_NOTCONNECTED:
			case LEVEL_CONNECTING_NO_SERVER_REPLY_YET:
			case LEVEL_CONNECTING_SERVER_REPLIED:
			case UNKNOWN_LEVEL:
			default:
				return R.drawable.ic_cloud_off_black_24dp;
		}
	}

	// Usado também pelo tunnel VPN
	public static PendingIntent getGraphPendingIntent(Context context) {
		Intent intent = null;
		Class<? extends Activity> mainActivityClass = SocksHttpCore.getMainActivityClass();
		if (mainActivityClass != null) {
			intent = new Intent(context, mainActivityClass);
		} else {
			intent = context.getPackageManager().getLaunchIntentForPackage(context.getPackageName());
		}

		if (intent == null) {
			intent = new Intent();
		}
		intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT | Intent.FLAG_ACTIVITY_SINGLE_TOP);

		int flags = PendingIntent.FLAG_UPDATE_CURRENT;
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
			flags |= PendingIntent.FLAG_IMMUTABLE;
		}
		return PendingIntent.getActivity(context, 0, intent, flags);
	}


	/**
	 * SkStatus.StateListener
	 */

	@Override
	public void updateState(String state, String msg, int resid, ConnectionStatus level, Intent intent) {

		// If the process is not running, ignore any state,
		// Notification should be invisible in this state

		if (mTunnelThread == null)
			return;

		String channel = NOTIFICATION_CHANNEL_NEWSTATUS_ID;
		if (level.equals(ConnectionStatus.LEVEL_CONNECTED)) {
		}

		String stateMsg = getString(SkStatus.getLocalizedState(SkStatus.getLastState()));
		showNotification(stateMsg, channel, 0, level, null);
	}



	/**
	 * Tunnel Broadcast
	 */

	private ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() {
		@Override
		public void onAvailable(Network net) {
			SkStatus.logDebug("Red disponible");
		}

		@Override
		public void onLost(Network net) {
			SkStatus.logDebug("Red perdida");
		}

		@Override
		public void onUnavailable() {
			SkStatus.logDebug("Red indisponible");
		}
	};

	public static final String TUNNEL_SSH_RESTART_SERVICE = SocksHttpService.class.getName() + "::restartservicebroadcast",
	TUNNEL_SSH_STOP_SERVICE = SocksHttpService.class.getName() + "::stopservicebroadcast";

	private void startTunnelBroadcast() {
		if (Build.VERSION.SDK_INT >= 24) {
			connMgr.registerDefaultNetworkCallback(networkCallback);
		}

		IntentFilter broadcastFilter = new IntentFilter();
		broadcastFilter.addAction(TUNNEL_SSH_STOP_SERVICE);
		broadcastFilter.addAction(TUNNEL_SSH_RESTART_SERVICE);

		LocalBroadcastManager.getInstance(this)
			.registerReceiver(mTunnelSSHBroadcastReceiver, broadcastFilter);
	}

	private void stopTunnelBroadcast() {
		LocalBroadcastManager.getInstance(this)
			.unregisterReceiver(mTunnelSSHBroadcastReceiver);

		if (Build.VERSION.SDK_INT >= 24)
			connMgr.unregisterNetworkCallback(networkCallback);
	}



	private BroadcastReceiver mTunnelSSHBroadcastReceiver = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context, Intent intent) {
			final String action = intent.getAction();

			if (action == null) {
				return;
			}

			if (action.equals(TUNNEL_SSH_RESTART_SERVICE)) {
				new Thread(new Runnable() {
						@Override
						public void run() {
							if (mTunnelManager != null) {
								mTunnelManager.reconnectSSH();
							} else {
								startTunnel();
							}
						}
					}).start();
			}

			else if (action.equals(TUNNEL_SSH_STOP_SERVICE)) {
				endTunnelService();
			}
		}
	};

	private static String lastStateMsg;

	protected void networkStateChange(Context context, boolean showStatusRepetido) {
		String netstatestring;

		try {
			// deprecated in 29
			NetworkInfo networkInfo = connMgr.getActiveNetworkInfo();

			if (networkInfo == null) {
				netstatestring = "Sin conexión";
			} else {
				String subtype = networkInfo.getSubtypeName();
				if (subtype == null)
					subtype = "";
				String extrainfo = networkInfo.getExtraInfo();
				if (extrainfo == null)
					extrainfo = "";

				/*
				 if(networkInfo.getType()==android.net.ConnectivityManager.TYPE_WIFI) {
				 WifiManager wifiMgr = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
				 WifiInfo wifiinfo = wifiMgr.getConnectionInfo();
				 extrainfo+=wifiinfo.getBSSID();

				 subtype += wifiinfo.getNetworkId();
				 }*/


				netstatestring = String.format("%2$s %4$s to %1$s %3$s", networkInfo.getTypeName(),
											   networkInfo.getDetailedState(), extrainfo, subtype);
			}

		} catch (Exception e) {
			netstatestring = e.getMessage();
		}

		if (showStatusRepetido || !netstatestring.equals(lastStateMsg))
			SkStatus.logInfo(netstatestring);

		lastStateMsg = netstatestring;
	}


}