/**
VERSIRCULO DEL DIA:

ISAIAS 56:12

Venid, dicen, tomemos vino,
embriaguémonos de sidra; y
será el día de mañana como este,
o mucho más excelente.


Amen.

**/


/**

POSDATA:

DAME VPS

**/



package com.latamdex.http;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.Notification;
import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.IntentSender;
import android.content.SharedPreferences;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.PersistableBundle;
import android.telephony.TelephonyManager;
import android.text.Editable;
import android.text.Html;
import android.text.InputType;
import android.text.TextWatcher;
import android.util.Base64;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatRadioButton;
import androidx.appcompat.widget.SwitchCompat;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.DialogFragment;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.dexvpn.versiondos.R;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.OnUserEarnedRewardListener;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardItem;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.tabs.TabLayout;
import com.google.android.play.core.appupdate.AppUpdateInfo;
import com.google.android.play.core.appupdate.AppUpdateManager;
import com.google.android.play.core.appupdate.AppUpdateManagerFactory;
import com.google.android.play.core.install.InstallState;
import com.google.android.play.core.install.InstallStateUpdatedListener;
import com.google.android.play.core.install.model.AppUpdateType;
import com.google.android.play.core.install.model.InstallStatus;
import com.google.android.play.core.install.model.UpdateAvailability;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.ump.ConsentForm;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.FormError;
import com.google.android.ump.UserMessagingPlatform;
import com.latamdex.http.activities.AboutActivity;
import com.latamdex.http.activities.BaseActivity;
import com.latamdex.http.activities.ConfigGeralActivity;
import com.latamdex.http.adapter.LogsAdapter;
import com.latamdex.http.servers.ServersActivity;
import com.latamdex.http.util.AESCrypt;
import com.latamdex.http.util.ConfigUpdate;
import com.latamdex.http.util.ConfigUtil;
import com.latamdex.ultrasshservice.LaunchVpn;
import com.latamdex.ultrasshservice.SocksHttpService;
import com.latamdex.ultrasshservice.StatisticGraphData;
import com.latamdex.ultrasshservice.StatisticGraphData.DataTransferStats;
import com.latamdex.ultrasshservice.config.ConfigParser;
import com.latamdex.ultrasshservice.config.PasswordCache;
import com.latamdex.ultrasshservice.config.Settings;
import com.latamdex.ultrasshservice.logger.ConnectionStatus;
import com.latamdex.ultrasshservice.logger.SkStatus;
import com.latamdex.ultrasshservice.tunnel.TunnelManagerHelper;
import com.latamdex.ultrasshservice.tunnel.TunnelUtils;
import com.latamdex.ultrasshservice.util.SkProtect;
import com.nostra13.universalimageloader.core.DisplayImageOptions;
import com.nostra13.universalimageloader.core.ImageLoader;
import com.nostra13.universalimageloader.core.ImageLoaderConfiguration;
import com.sdsmdg.tastytoast.TastyToast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.security.GeneralSecurityException;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeUnit;

import cn.pedant.SweetAlert.widget.SweetAlertDialog;
import me.dawson.proxyserver.ui.ProxySettings;
import pl.droidsonroids.gif.GifImageView;


public class LatamMainActivity extends BaseActivity
	implements View.OnClickListener, RadioGroup.OnCheckedChangeListener,
CompoundButton.OnCheckedChangeListener, SkStatus.StateListener
{
	private static final String TAG = LatamMainActivity.class.getSimpleName();
	private static final String UPDATE_VIEWS = "MainUpdate";
	public static final String OPEN_LOGS = "com.latamdex.http:openLogs";
	private ConsentInformation consentInformation;
	private ConsentForm consentForm;
    private LogsAdapter mLogAdapter;
	//updateappmanagermandarin
	private AppUpdateManager mAppUpdateManager;
	private static final int RC_APP_UPDATE = 100;
	private static final int RC_NOTIFICATION_PERMISSION = 101;
	//updateappmanagermandarin 	implementation 'com.google.android.play:core:1.10.3'
    private RecyclerView logList;
	private DrawerLayout drawerLayout;

	private TextView vencimentoDate;
	private TextView diasRestantes;
	private TextView avisos;
	private TextView usuario;
	private TextView infolayout;
	String URLServer = "http://129.151.121.179:6888/checkUser";
	private TextView textstatus;
	private TextView status;
	private TextView operador;


	boolean spinnerTouched = false;

	private String getuser;

    private ViewPager vp;

    private TabLayout tabs;


//ads google
	public static final boolean DEBUG_ADS = true; // Set to false to disable ads during development/testing
	private InterstitialAd success;
	private static final String Inters = "ca-app-pub-3940256099942544/1033173712";
	private InterstitialAd interstitialAd;
	private InterstitialAd mInterstitialAd;
	boolean isLoading;
	private AdView adsBannerView;
	private RewardedAd rewardedAd;
	private static final String AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917";



	private DrawerPanelMain mDrawerPanel;

	private Settings mConfig;
	private Toolbar toolbar_main;
	private Handler mHandler;
	private LinearLayout mainLayout;

     private GifImageView nubed;
    private GifImageView nubep;
   private GifImageView nubenud;
   private GifImageView nubenup;

	private Button starterButton;
	LinearLayout cambiocolorlayout,cambiocolorlayout1;
	public TextView Ports;
	private TextView Mtds;
    private String PREFS_KEY = "mispreferencias";


	private ConfigUtil config;

    private static final String[] tabTitle = {"INICIO","REGISTRO"};

	private TextView bytes_in, bytes_out;

	private SweetAlertDialog pDialog;

	private CountDownTimer mCountDownTimer;
	private boolean mTimerRunning;
	private long saved_ads_time;
	private long mTimeLeftInMillis;
	private long mEndTime;
	private TextView usuario1;

	private TextView mTextViewCountDown;

//	private RewardedVideoAd rewardedAd;

	private boolean mTimerEnabled;

	private SweetAlertDialog mDialog;

	private AlertDialog dialog;

    private SweetAlertDialog nops;
    private TextView servername, serverinfo;
    private LinearLayout serverlayout;
    private ImageView serverimage;

//	private InterstitialAd mInterstitialAd;






	//////layouts mandarin


	String putoelqueloamandarin = "apiOnlineUser";
	String putoelqueloamandarin1 = "apiCheckUser";
	private ImageView iconomandarin;
	private TextView titulomandarin;
	private TextView messages;
	private ImageView fundodoapp;
	ImageLoader startfundo;
	DisplayImageOptions options;








	private boolean mShown, mShown2;

	private int PICK_FILE;

	private TextView NombreOperador;

	@Override
    protected void onCreate(@Nullable Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);

		mHandler = new Handler();
		mConfig = new Settings(this);
		config = new ConfigUtil(this);
		mDrawerPanel = new DrawerPanelMain(this);
		requestNotificationPermission();
       if (DEBUG_ADS) {
           loadAd();
           loadForm();
       }
MobileAds.initialize(this);
// Set tag for under age of consent. false means users are not under
		// age.
		ConsentRequestParameters params = new ConsentRequestParameters
				.Builder()
				.setTagForUnderAgeOfConsent(false)
				.build();

		consentInformation = UserMessagingPlatform.getConsentInformation(this);
		consentInformation.requestConsentInfoUpdate(
				this,
				params,
				new ConsentInformation.OnConsentInfoUpdateSuccessListener() {
					@Override
					public void onConsentInfoUpdateSuccess() {
						// The consent information state was updated.
						// You are now ready to check if a form is available.
					}
				},
				new ConsentInformation.OnConsentInfoUpdateFailureListener() {
					@Override
					public void onConsentInfoUpdateFailure(FormError formError) {
						// Handle the error.
					}
				});
		consentInformation.requestConsentInfoUpdate(
				this,
				params,
				new ConsentInformation.OnConsentInfoUpdateSuccessListener() {
					@Override
					public void onConsentInfoUpdateSuccess() {
						// The consent information state was updated.
						// You are now ready to check if a form is available.
						if (consentInformation.isConsentFormAvailable()) {
							loadForm();
						}
					}
				},
				new ConsentInformation.OnConsentInfoUpdateFailureListener() {
					@Override
					public void onConsentInfoUpdateFailure(FormError formError) {
						// Handle the error.
					}
				});


        final SharedPreferences prefs2= mConfig.getPrefsPrivate();
		getuser = prefs2.getString(Settings.USUARIO_KEY, "");
		new TorrentDetection(this, torrentList).init();
		mAppUpdateManager = AppUpdateManagerFactory.create(this);
		mAppUpdateManager.getAppUpdateInfo().addOnSuccessListener(new OnSuccessListener<AppUpdateInfo>()
		{
			@Override
			public void onSuccess(AppUpdateInfo result) {
				if(result.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE && result.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE))
				{
					try {
						mAppUpdateManager.startUpdateFlowForResult(result, AppUpdateType.IMMEDIATE, LatamMainActivity.this,
								RC_APP_UPDATE);

					} catch (IntentSender.SendIntentException e) {}}
			}
		});
		mAppUpdateManager.registerListener(installUpdatelistener);

		Thread.setDefaultUncaughtExceptionHandler(new ExceptionHandler(this));

        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT); // portrait only

		SharedPreferences prefs = getSharedPreferences(SocksHttpApp.PREFS_GERAL, Context.MODE_PRIVATE);

		boolean showFirstTime = prefs.getBoolean("connect_first_time", true);
		int lastVersion = prefs.getInt("last_version", 0);

		// se primeira vez
		if (showFirstTime)
        {
            SharedPreferences.Editor pEdit = prefs.edit();
            pEdit.putBoolean("connect_first_time", false);
            pEdit.apply();

			Settings.setDefaultConfig(this);

		//	showBoasVindas();
        }

		try {
			int idAtual = ConfigParser.getBuildId(this);

			if (lastVersion < idAtual) {
				SharedPreferences.Editor pEdit = prefs.edit();
				pEdit.putInt("last_version", idAtual);
				pEdit.apply();

				// se estiver atualizando
				if (!showFirstTime) {
					if (lastVersion <= 12) {
						Settings.setDefaultConfig(this);
						Settings.clearSettings(this);

					//	Toast.makeText(this, "As configurações foram limpas para evitar bugs",
					//		Toast.LENGTH_LONG).show();
					}
				}

			}
		} catch(IOException e) {}


		// set layout
		doLayout();

		//Usuarios Online
		loadServer1();

		// verifica se existe algum problema
		SkProtect.CharlieProtect();

		// recebe local dados
		IntentFilter filter = new IntentFilter();
		filter.addAction(UPDATE_VIEWS);
		filter.addAction(OPEN_LOGS);


		//Version Config
		TextView version = (TextView)findViewById ( R.id.config_version_info); // version update
		version.setText("" + config.getVersion()); //version update


		LocalBroadcastManager.getInstance(this)
			.registerReceiver(mActivityReceiver, filter);

		doUpdateLayout();

	//	set ADS



		mTextViewCountDown = (TextView) findViewById(R.id.tvTimeRemaining);

	// welcomeNotif();
     if (DEBUG_ADS) {
         showInterstitial();
     }

        setMainView();
	}

	public void checkUser1 (View view){
		checkUser();
	}
	//ChecUser vps manager creditos @gatesccn12

	private boolean acceso = false;
	private void checkUser() {
//ECHO POR EL MASTER DE TU HERMANA
// EL MANDARIN SNIFF
		String HardwareID = android.provider.Settings.Secure.getString(getContentResolver(),android.provider.Settings.Secure.ANDROID_ID);
		Thread thread = new Thread(new Runnable() {
			@Override
			public void run() {
				//ECHO POR EL MASTER DE TU HERMANA
// EL MANDARIN SNIFF
				try {
					int pos1 = mainposition();
					String checkuser = config.getServersArray().getJSONObject(pos1).getString("apiCheckUser");
					Thread.sleep(1*1000);
					URL url = new URL(checkuser);
					HttpURLConnection conn = (HttpURLConnection) url.openConnection();
					conn.setRequestMethod("POST");
					conn.setRequestProperty("Content-Type", "application/json;charset=UTF-8");
					conn.setRequestProperty("Accept","application/json");
					conn.setDoOutput(true);
					conn.setDoInput(true);
					JSONObject jsonParam = new JSONObject();
					jsonParam.put("user", HardwareID);
					Log.i("JSON", jsonParam.toString());
					DataOutputStream os = new DataOutputStream(conn.getOutputStream());
					//os.writeBytes(URLEncoder.encode(jsonParam.toString(), "UTF-8"));
					os.writeBytes(jsonParam.toString());
					os.flush();
					os.close();
					if (conn.getResponseCode() == HttpURLConnection.HTTP_OK) {
						try (BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
							String result;
							while ((result = bufferedReader.readLine()) != null) {
								if (result.equals("not exist")) {
									//ECHO POR EL MASTER DE TU HERMANA
// EL MANDARIN SNIFF
									runOnUiThread(new Runnable() {
										@Override
										public void run() {
											pDialog = new SweetAlertDialog(LatamMainActivity.this, SweetAlertDialog.PROGRESS_TYPE);
											pDialog.getProgressHelper().setBarColor(Color.parseColor("#206ba3"));
											pDialog.setTitleText("Error");
											pDialog.setContentText("Usuario Expirado o no Registrado");
											pDialog.setCancelable(true);
											pDialog.show();
										}
									});
									//ECHO POR EL MASTER DE TU HERMANA
// EL MANDARIN SNIFF

								} else {
									infousermandarin(result);
								}
								Log.d("JSON", result);

							}
						}
					} else if (conn.getResponseCode() == 401) {
						runOnUiThread(new Runnable() {
							@Override
							//ECHO POR EL MASTER DE TU HERMANA
// EL MANDARIN SNIFF
							public void run() {
								pDialog = new SweetAlertDialog(LatamMainActivity.this, SweetAlertDialog.PROGRESS_TYPE);
								pDialog.getProgressHelper().setBarColor(Color.parseColor("#206ba3"));
								pDialog.setTitleText("Error");
								pDialog.setContentText("Ocurrio un error al obtener el Usuario");
								pDialog.setCancelable(true);
								pDialog.show();
							}
						});
						//ECHO POR EL MASTER DE TU HERMANA
// EL MANDARIN SNIFF
					} else {
						pDialog = new SweetAlertDialog(LatamMainActivity.this, SweetAlertDialog.PROGRESS_TYPE);
						pDialog.getProgressHelper().setBarColor(Color.parseColor("#206ba3"));
						pDialog.setTitleText("Error");
						pDialog.setContentText("Ocurrio un error al obtener el Usuario");
						pDialog.setCancelable(true);
						pDialog.show();
					}
					conn.disconnect();
					//ECHO POR EL MASTER DE TU HERMANA
// EL MANDARIN SNIFF
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		thread.start();
		if (acceso) {
			//stop();
		} else {
			// Denegar acceso a la funcionalidad adicional aquí.
			//	TastyToast.makeText(getApplicationContext(), "COMPROBANDO ACCESO", TastyToast.LENGTH_LONG, TastyToast.DEFAULT);

		}
	}
	private void infousermandarin(final String result) {
		//MUESTRA FECHA Y COMPROBACIONES
		final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
		DateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
		Date hoje = new Date();
		final String CurrentDate = dateFormat.format(hoje);

		runOnUiThread(new Runnable() {
			@Override
			public void run() {
				//FORMATA DATA
				String data = formatDate(result);

				//COMPRUEBE LOS DÍAS RESTANTES
				try {
					Date firstDate = sdf.parse(CurrentDate);
					Date secondDate = sdf.parse(data);

					long diff = secondDate.getTime() - firstDate.getTime();
					TimeUnit time = TimeUnit.DAYS;
					long dias_diferenca = time.convert(diff, TimeUnit.MILLISECONDS);
					int dias_diferenca_int = (int) dias_diferenca;
					acceso = true;
					String id_token = android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);
//aqui el alerts
//lolmandarin
					View inflate = ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.checkuserdialogmandarina, (ViewGroup) null);
					AlertDialog.Builder builder = new AlertDialog.Builder(LatamMainActivity.this);
					builder.setView(inflate);
					PreferenceManager.getDefaultSharedPreferences(LatamMainActivity.this);
					iconomandarin = (ImageView) inflate.findViewById(R.id.icon);
					titulomandarin = (TextView) inflate.findViewById(R.id.title);
					LatamMainActivity.this.messages = (TextView) inflate.findViewById(R.id.message);
					//TextView positivetxt = (TextView) inflate.findViewById(R.id.positiveTxt);
					TextView negativetxt = (TextView) inflate.findViewById(R.id.negativeTxt);
					negativetxt.setText("Cerrar");
					//positivetxt.setText("En Linea");
					iconomandarin.setImageResource(R.drawable.ic_launcher);
					titulomandarin.setText("Informacion Del Usuario");
					String ja= (Html.fromHtml("<b><font color='#FF9F00'>ID Token: </font></b>") + id_token + "\n\n" + Html.fromHtml("<b><font color='#FF0000'>Tiempo Restante </color></b>") + dias_diferenca_int + " Dias" + "\n\n" + Html.fromHtml("<b><font color='#41FF99'>\uD83D\uDDD3 Fecha de Expiracion</font></b>") + "\n" + data);
					messages.setText(ja);
					final AlertDialog create = builder.create();
					create.setCancelable(true);
					create.getWindow().setBackgroundDrawable(new ColorDrawable(0));
					create.getWindow().setGravity(17);
					create.show();

					((CardView) inflate.findViewById(R.id.negativeBtn)).setOnClickListener(new View.OnClickListener() {
						public void onClick(View view) {
							create.dismiss();
							//Toast.makeText(LatamMainActivity.this, "apaggarboton", Toast.LENGTH_SHORT).show();
						}
					});

					NotificationManager notificationManager = (NotificationManager) getSystemService(Context.NOTIFICATION_SERVICE);
					Notification.Builder notification = new Notification.Builder(LatamMainActivity.this);

					if (dias_diferenca_int <= 1+2+3+5+6+7+8+9+10){
						notification.setContentTitle(getString(R.string.app_name))
								.setContentText(("Restan "+ dias_diferenca_int + " días para renovar su servicio ?"))
								.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.drawable.ic_notyif))
								.setDefaults(Notification.DEFAULT_ALL)
								.setPriority(Notification.PRIORITY_HIGH)
								.setShowWhen(true)
								.setSmallIcon(R.drawable.ic_noty);
						notificationManager.notify(4130,notification.getNotification());
					} else if (dias_diferenca_int == 11+12+13+14+15+16+17) {
						notification.setContentTitle(getString(R.string.app_name))
								.setContentText(("Genial ?? vas ala mitad del servicio " + dias_diferenca_int + " Dias Restan!!"))
								.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.drawable.ic_notyif))
								.setDefaults(Notification.DEFAULT_ALL)
								.setPriority(Notification.PRIORITY_HIGH)
								.setShowWhen(true)
								.setSmallIcon(R.drawable.ic_noty);
						notificationManager.notify(4130,notification.getNotification());
					} else if (dias_diferenca_int == 18+19+20+21+22+23+24+25+26+27+28+29+30) {
						notification.setContentTitle(getString(R.string.app_name))
								.setContentText(("Gracias!! por contratar el servicio " + dias_diferenca_int + " Dias Restan!!"))
								.setLargeIcon(BitmapFactory.decodeResource(getResources(), R.drawable.ic_notyif))
								.setDefaults(Notification.DEFAULT_ALL)
								.setPriority(Notification.PRIORITY_HIGH)
								.setShowWhen(true)
								.setSmallIcon(R.drawable.ic_noty);
						notificationManager.notify(4130,notification.getNotification());
					} else {
						//   avisos.setText("");
					}


				} catch (Exception e) {
					e.printStackTrace();
				}

			}
		});
	}
	public static String formatDate(String data){
		String dateStr = data;
		String returnString = "";
		try{
			SimpleDateFormat sdf = new SimpleDateFormat("ddMMyyyy");
			Date date = sdf.parse(dateStr);
			sdf = new SimpleDateFormat("dd/MM/yyyy");
			dateStr = sdf.format(date);
			returnString = dateStr;

		} catch (Exception e) {
			e.printStackTrace();
		}
		return returnString;
	}

	public void showDefaultToast(View view) {
        TastyToast.makeText(getApplicationContext(), "This is Default Toast", TastyToast.LENGTH_LONG,
							TastyToast.DEFAULT);
    }

	public void showErrorToast(View view) {
        TastyToast.makeText(getApplicationContext(), "Downloading failed ! Try again later ", TastyToast.LENGTH_LONG,
							TastyToast.ERROR);
    }

	public void loadForm() {
		// Loads a consent form. Must be called on the main thread.
		UserMessagingPlatform.loadConsentForm(
				this,
				new UserMessagingPlatform.OnConsentFormLoadSuccessListener() {
					@Override
					public void onConsentFormLoadSuccess(ConsentForm consentForm) {
						LatamMainActivity.this.consentForm = consentForm;
						if (consentInformation.getConsentStatus() == ConsentInformation.ConsentStatus.REQUIRED) {
							consentForm.show(
									LatamMainActivity.this,
									new ConsentForm.OnConsentFormDismissedListener() {
										@Override
										public void onConsentFormDismissed(@Nullable FormError formError) {
											if (consentInformation.getConsentStatus() == ConsentInformation.ConsentStatus.OBTAINED) {
												// App can start requesting ads.
											}

											// Handle dismissal by reloading form.
											loadForm();
										}
									});
						}
					}
				},
				new UserMessagingPlatform.OnConsentFormLoadFailureListener() {
					@Override
					public void onConsentFormLoadFailure(FormError formError) {
						// Handle Error.
					}
				}
		);

	}

    /** Interstitial Ads **/

	private void loadRewardedAd() {


        if (rewardedAd == null) {
            isLoading = true;

            AdRequest adRequest = new AdRequest.Builder().build();
            RewardedAd.load(
                    this,
                    AD_UNIT_ID, adRequest,


        new RewardedAdLoadCallback() {
    @Override
    public void onAdFailedToLoad( LoadAdError loadAdError) {
        rewardedAd = null;
    Toast.makeText(LatamMainActivity.this, "Error Al Cargar Su Recompensa", Toast.LENGTH_LONG).show();
	}

    @Override
    public void onAdLoaded(RewardedAd rewardedAd) {
        LatamMainActivity.this.rewardedAd = rewardedAd;
        LatamMainActivity.this.isLoading = false;

        showRewardedVideo();
    }
});
}
	}

private void showRewardedVideo() {
        if (rewardedAd == null) {
        return;
        }
        rewardedAd.setFullScreenContentCallback(
        new FullScreenContentCallback() {
@Override
public void onAdShowedFullScreenContent() {


        }

@Override
public void onAdFailedToShowFullScreenContent(AdError adError) {
        rewardedAd = null;

        }
@Override
public void onAdDismissedFullScreenContent() {
        rewardedAd = null;
        }
        });
        Activity activityContext = LatamMainActivity.this;
        rewardedAd.show(
        activityContext,
        new OnUserEarnedRewardListener()
		{
@Override
public void onUserEarnedReward(RewardItem rewardItem) {
	long ads_time = 2 * rewardItem.getAmount() * 3600 * 1000;
	addTime(ads_time);
	//  Toast.makeText(MandarinRomXMainActivity.this, "2 Horas Añadidas A Tu Tiempo!!", Toast.LENGTH_LONG).show();
	LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
	View inflate = inflater.inflate(R.layout.dos_horas, (ViewGroup) null);
	AlertDialog.Builder builer = new AlertDialog.Builder(LatamMainActivity.this);
	builer.setView(inflate);
	LinearLayout atrasx2 = inflate.findViewById(R.id.aceptar2);
	// LinearLayout bubu = inflate.findViewById(R.id.actualizarx2);
	final AlertDialog alert = builer.create();
	alert.setCanceledOnTouchOutside(false);
	alert.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
	alert.getWindow().getAttributes().windowAnimations = R.style.dialog;
	alert.show();

	atrasx2.setOnClickListener(new View.OnClickListener() {
		@Override
		public void onClick(View v) {
			try
			{
				alert.dismiss();

			}
			catch (Exception e)
			{
				e.printStackTrace();
			}

		}});

        }
        });
        }







	public void onRewarded(RewardItem rewardItem)
	{
		long ads_time = 2 * rewardItem.getAmount() * 3600 * 1000;
		addTime(ads_time);
		//  Toast.makeText(MandarinRomXMainActivity.this, "2 Horas Añadidas A Tu Tiempo!!", Toast.LENGTH_LONG).show();
		LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		View inflate = inflater.inflate(R.layout.dos_horas, (ViewGroup) null);
		AlertDialog.Builder builer = new AlertDialog.Builder(this);
		builer.setView(inflate);
		LinearLayout atrasx2 = inflate.findViewById(R.id.aceptar2);
		// LinearLayout bubu = inflate.findViewById(R.id.actualizarx2);
		final AlertDialog alert = builer.create();
		alert.setCanceledOnTouchOutside(false);
		alert.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		alert.getWindow().getAttributes().windowAnimations = R.style.dialog;
		alert.show();

		atrasx2.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				try
				{
					alert.dismiss();

				}
				catch (Exception e)
				{
					e.printStackTrace();
				}

			}});



	}











 private void showInterstitial() {
        if (interstitialAd != null) {
            interstitialAd.show(this);
        } else {
            //loadAd();
            //Toast.makeText(this, "Ad did not load", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadAd() {
        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(this, Inters, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        // The mInterstitialAd reference will be null until
                        // an ad is loaded.
                        LatamMainActivity.this.interstitialAd = interstitialAd;
                        //Log.i(TAG, "onAdLoaded");

                        interstitialAd.setFullScreenContentCallback(
                                new FullScreenContentCallback() {
                                    @Override
                                    public void onAdDismissedFullScreenContent() {
                                        // Called when fullscreen content is dismissed.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.

                                        LatamMainActivity.this.interstitialAd = null;
                                        //Log.d("TAG", "The ad was dismissed.");
                                    }

                                    @Override
                                    public void onAdFailedToShowFullScreenContent(AdError adError) {
                                        // Called when fullscreen content failed to show.
                                        // Make sure to set your reference to null so you don't
                                        // show it a second time.
                                        loadAd();
                                        LatamMainActivity.this.interstitialAd = null;
                                        //Log.d("TAG", "The ad failed to show.");
                                    }

                                    @Override
                                    public void onAdShowedFullScreenContent() {
                                        // Called when fullscreen content is shown.
                                        //Log.d("TAG", "The ad was shown.");
                                    }
                                });
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        // Handle the error
                        //Log.i(TAG, loadAdError.getMessage());
                        interstitialAd = null;

                        String error =
                                String.format(
                                        "domain: %s, code: %d, message: %s",
                                        loadAdError.getDomain(), loadAdError.getCode(), loadAdError.getMessage());
               /* Toast.makeText(
                        MainActivity.this, "onAdFailedToLoad() with error: " + error, Toast.LENGTH_SHORT)
                        .show();*/
                    }
                });
    }





	private String[] torrentList = new String[] {
		"com.termux",
		"com.tdo.showbox",
		"com.nitroxenon.terrarium",
		"com.pklbox.translatorspro",
		"com.xunlei.downloadprovider",
		"com.epic.app.iTorrent",
		"hu.bute.daai.amorg.drtorrent",
		"com.mobilityflow.torrent.prof",
		"com.brute.torrentolite",
		"com.nebula.swift",
		"tv.bitx.media",
		"com.DroiDownloader",
		"bitking.torrent.downloader",
		"org.transdroid.lite",
		"com.mobilityflow.tvp",
		"com.gabordemko.torrnado",
		"com.frostwire.android",
		"com.vuze.android.remote",
		"com.akingi.torrent",
		"com.utorrent.web",
		"com.paolod.torrentsearch2",
		"com.delphicoder.flud.paid",
		"com.teeonsoft.ztorrent",
		"megabyte.tdm",
		"com.bittorrent.client.pro",
		"com.mobilityflow.torrent",
		"com.utorrent.client",
		"com.utorrent.client.pro",
		"com.bittorrent.client",
		"torrent",
		"com.AndroidA.DroiDownloader",
		"com.indris.yifytorrents",
		"com.delphicoder.flud",
		"com.oidapps.bittorrent",
		"dwleee.torrentsearch",
		"com.vuze.torrent.downloader",
		"megabyte.dm",
		"com.fgrouptech.kickasstorrents",
		"com.jrummyapps.rootbrowser.classic",
		"com.bittorrent.client",
		"hu.tagsoft.ttorrent.lite",
		"co.we.torrent",
        "com.gmail.heagoo.apkeditor.pro"};


	private void start(){

		if (saved_ads_time == 0){

			Toast.makeText(LatamMainActivity.this, "Tu Tiempo Expirara, click ADD TIME to renew access!", Toast.LENGTH_LONG).show();

			long millisInput = 500 * 500;

			setTime(millisInput);
		}

		if (!mTimerRunning){

         	startTimer();
		}

    }


	private void stop(){
		if (mTimerRunning){
			pauseTimer();
		}

	}

	private void addTime(long time){

		setTime(time);

		if (mTimerRunning){
			pauseTimer();
		}

		startTimer();
	}

	private void pauseTimer() {
		mCountDownTimer.cancel();
		mTimerRunning = false;

	}

	private void updateCountDownText(){

		long days = TimeUnit.MILLISECONDS.toDays(mTimeLeftInMillis);
		long daysMillis = TimeUnit.DAYS.toMillis(days);

		long hours = TimeUnit.MILLISECONDS.toHours(mTimeLeftInMillis - daysMillis);
		long hoursMillis = TimeUnit.HOURS.toMillis(hours);

		long minutes = TimeUnit.MILLISECONDS.toMinutes(mTimeLeftInMillis - daysMillis - hoursMillis);
		long minutesMillis = TimeUnit.MINUTES.toMillis(minutes);

		long seconds = TimeUnit.MILLISECONDS.toSeconds(mTimeLeftInMillis - daysMillis - hoursMillis - minutesMillis);

		String resultString = days + "d:" + hours + "h:" + minutes + "m:" + seconds + "s";

		mTextViewCountDown.setText(resultString);




	}

	private void setTime(long milliseconds) {

		saved_ads_time = mTimeLeftInMillis + milliseconds;

		mTimeLeftInMillis = saved_ads_time;
		updateCountDownText();


	}

	private void saveTime(){
		SharedPreferences saved_current_time = getSharedPreferences("time", Context.MODE_PRIVATE);

		SharedPreferences.Editor time_edit = saved_current_time.edit();

		time_edit.putLong("SAVED_TIME", mTimeLeftInMillis);

		time_edit.apply();
	}

	private void resumeTime(){
		SharedPreferences time = getSharedPreferences("time", Context.MODE_PRIVATE);
        long saved_time = time.getLong("SAVED_TIME", 0);

		setTime(saved_time);

		// Use this code to continue time if app close accidentally while connected

		String state = SkStatus.getLastState();

	    if (SkStatus.SSH_CONECTADO.equals(state)) {

			if (!mTimerRunning){
				startTimer();
			}
		}

		mTimerEnabled = true;
	}

	private void startTimer() {
		mEndTime = System.currentTimeMillis() + mTimeLeftInMillis;
		mCountDownTimer = new CountDownTimer(mTimeLeftInMillis, 1000) {


			@Override
			public void onTick(long millisUntilFinished) {
				mTimeLeftInMillis = millisUntilFinished;
				saveTime();
				updateCountDownText();
			}
			@Override
			public void onFinish() {
				mTimerRunning = false;
				pauseTimer();
				saved_ads_time = 0;

				// Code for auto stop vpn (sockshtttp)

				Intent stopVPN = new Intent(SocksHttpService.TUNNEL_SSH_STOP_SERVICE);
				LocalBroadcastManager.getInstance(LatamMainActivity.this)
					.sendBroadcast(stopVPN);

				Toast.makeText(LatamMainActivity.this,"tu Tiempo Expiro! Click Add + Time to renew access!", Toast.LENGTH_LONG).show();

			}

		}.start();
		mTimerRunning = true;


	}







	/**
	 * Layout
	 */

    public void saveValuePreference(Context context, Boolean mostrar) {
		SharedPreferences settings = context.getSharedPreferences(PREFS_KEY, MODE_PRIVATE);
		SharedPreferences.Editor editor;
		editor = settings.edit();
		editor.putBoolean("license", mostrar);
		editor.commit();
	}



	public boolean getValuePreference(Context context) {
		SharedPreferences preferences = context.getSharedPreferences(PREFS_KEY, MODE_PRIVATE);
		return  preferences.getBoolean("license", true);
	}

	private void doLayout() {
		setContentView(R.layout.activity_main_drawer);
		toolbar_main = (Toolbar) findViewById(R.id.toolbar_main);

        /*boolean muestra = getValuePreference(getApplicationContext());
		
       if(muestra){
			Intent myIntent = new Intent(PandaxMainActivity.this, MyIntro.class);
			startActivity(myIntent);
			saveValuePreference(getApplicationContext(), false);
		} */

		mDrawerPanel.setDrawer(toolbar_main);
		setSupportActionBar(toolbar_main);

		// set ADS
		adsBannerView = (AdView) findViewById(R.id.ad_view_f);

        if (DEBUG_ADS && TunnelUtils.isNetworkOnline(LatamMainActivity.this)) {
            adsBannerView.setAdListener(new AdListener() {
                @Override
                public void onAdLoaded() {
                    if (adsBannerView != null) {
                        adsBannerView.setVisibility(View.VISIBLE);
                    }
                }
            });
            adsBannerView.loadAd(new AdRequest.Builder()
                    .build());
        } else if (adsBannerView != null) {
            adsBannerView.setVisibility(View.GONE);
        }

		mainLayout = (LinearLayout) findViewById(R.id.activity_mainLinearLayout);
		starterButton = (Button) findViewById(R.id.activity_starterButtonMain);

        serverlayout = findViewById(R.id.layout_mainservers);
            serverlayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    startActivity(new Intent(LatamMainActivity.this, ServersActivity.class));
                }
            });
            serverimage = findViewById(R.id.imagemainlayout);
            servername = findViewById(R.id.nombremainlayout);
            serverinfo = findViewById(R.id.infomainlayout);

        final SharedPreferences prefs = mConfig.getPrefsPrivate();
        SharedPreferences.Editor edit = prefs.edit();
		final SharedPreferences sPrefs = mConfig.getPrefsPrivate();
        sPrefs.edit().putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, false).apply();
		sPrefs.edit().putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_PROXY).apply();
        config.preload();
		status = (TextView) findViewById(R.id.monsour_stats);
		updateConfig(true);

        nubed = (GifImageView) findViewById(R.id.nubed);
        nubep = (GifImageView) findViewById(R.id.nubep);
       nubenup = (GifImageView) findViewById(R.id.nubenup);
       nubenud = (GifImageView) findViewById(R.id.nubenud);
		fundodoapp = (ImageView) findViewById(R.id.fundodoapp);
		String BackgroundLink = config.getBackgroundLink();
		startfundo = ImageLoader.getInstance();
		startfundo.init(ImageLoaderConfiguration.createDefault(getApplicationContext()));
		options = new DisplayImageOptions.Builder()
				.cacheInMemory()
				.cacheOnDisc()
				.build();
		startfundo.displayImage(BackgroundLink, fundodoapp, options);

		/*Spinner spinnerTunnelType = (Spinner) findViewById(R.id.activity_mainTunnelTypeSpinner);
		String[] items = new String[]{"SSH DIRECT", "SSH + PROXY", "SSH + SSL (beta)"};
		//create an adapter to describe how the items are displayed, adapters are used in several places in android.
		//There are multiple variations of this, but this is the basic variant.
		ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, items);
		//set the spinners adapter to the previously created one.
		spinnerTunnelType.setAdapter(adapter);*/

		cambiocolorlayout = findViewById(R.id.bajomandarin);
		cambiocolorlayout1 = findViewById(R.id.bajomandarin1);
		Mtds = (TextView)findViewById(R.id.mtds);
		starterButton.setOnClickListener(this);

		bytes_in = (TextView) findViewById (R.id.bytes_in);
		bytes_out = (TextView) findViewById (R.id.bytes_out);

        edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, !true);

        doTabs();
	}
	public void Settingsmandarin(View view){
		Intent intentSettings = new Intent(this, ConfigGeralActivity.class);
		startActivity(intentSettings);

	}
	private void loading(){
		pDialog = new SweetAlertDialog(this, SweetAlertDialog.PROGRESS_TYPE);
		pDialog.getProgressHelper().setBarColor(Color.parseColor("#0B9078"));
		pDialog.setTitleText("Buscando Actualizacion");
		pDialog.setContentText("Por favor espera mientras carga.");
		pDialog.setCancelable(true);
		pDialog.show();
	}



    @Override
    public void onCheckedChanged(CompoundButton p1, boolean p2) {
    }

	public class DrawerPanelMain
	implements NavigationView.OnNavigationItemSelectedListener
	{
		private AppCompatActivity mActivity;

		public DrawerPanelMain(AppCompatActivity activity) {
			mActivity = activity;
		}


		private DrawerLayout drawerLayout;
		private ActionBarDrawerToggle toggle;

		public void setDrawer(Toolbar toolbar) {
			NavigationView drawerNavigationView = (NavigationView) mActivity.findViewById(R.id.drawerNavigationView);
			drawerLayout = (DrawerLayout) mActivity.findViewById(R.id.drawerLayoutMain);

			// set drawer
			toggle = new ActionBarDrawerToggle(mActivity,
											   drawerLayout, toolbar, R.string.open, R.string.cancel);

			drawerLayout.setDrawerListener(toggle);

			toggle.syncState();

			// set app info
			PackageInfo pinfo = getAppInfo(mActivity);
			if (pinfo != null) {
				String version_nome = pinfo.versionName;
				int version_code = pinfo.versionCode;
				String header_text = String.format("v. %s (%d)", version_nome, version_code);

				View view = drawerNavigationView.getHeaderView(0);

				TextView app_info_text = view.findViewById(R.id.nav_headerAppVersion);
				app_info_text.setText(header_text);
			}

			// set navigation view
			drawerNavigationView.setNavigationItemSelectedListener(this);
		}

		public ActionBarDrawerToggle getToogle() {
			return toggle;
		}

		public DrawerLayout getDrawerLayout() {
			return drawerLayout;
		}

		@Override
		public boolean onNavigationItemSelected(@NonNull MenuItem item) {
			int id = item.getItemId();

			if (id == R.id.update) {
				loading();
				updateConfig(false);
			    drawerLayout.closeDrawers();


				loadServer1();
			} else if (id == R.id.miSettings) {

					if (TunnelUtils.isActiveVpn(LatamMainActivity.this)) {
						Toast.makeText(LatamMainActivity.this, "Opcion Bloqueada \nPrimero Desactiva El Vpn", Toast.LENGTH_SHORT).show();
					} else {
						Intent intent = new Intent(mActivity, ConfigGeralActivity.class);
						intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
						mActivity.startActivity(intent);
					}
			} else if (id == R.id.hostshare) {
					Intent hostshare2 = new Intent(LatamMainActivity.this, ProxySettings.class);
					startActivity(hostshare2);
			} else if (id == R.id.grupo_telegram) {
					String url4 = "https://t.me/APP_DEX_VPN";
					Intent intent5 = new Intent(Intent.ACTION_VIEW, Uri.parse(url4));
					intent5.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					mActivity.startActivity(Intent.createChooser(intent5, mActivity.getText(R.string.open_with)));
			} else if (id == R.id.miAbout) {
					if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
						drawerLayout.closeDrawers();
					}
					Intent aboutIntent = new Intent(mActivity, AboutActivity.class);
					mActivity.startActivity(aboutIntent);
			}

			return true;
		}

	}


	public void doTabs() {
        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        mLogAdapter = new LogsAdapter(layoutManager,this);
        logList = (RecyclerView) findViewById(R.id.recyclerLog);
        logList.setAdapter(mLogAdapter);
        logList.setLayoutManager(layoutManager);
        mLogAdapter.scrollToLastPosition();
        vp = (ViewPager)findViewById(R.id.viewpager);
        tabs = (TabLayout)findViewById(R.id.tablayout);
        vp.setAdapter(new MyAdapter(Arrays.asList(tabTitle)));
        vp.setOffscreenPageLimit(2);
        tabs.setTabMode(TabLayout.MODE_FIXED);
        tabs.setTabGravity(TabLayout.GRAVITY_FILL);
        tabs.setupWithViewPager(vp);
        }

    public class MyAdapter extends PagerAdapter
    {

        @Override
        public int getCount()
        {
            // TODO: Implement this method
            return 2;
        }

        @Override
        public boolean isViewFromObject(View p1, Object p2)
        {
            // TODO: Implement this method
            return p1 == p2;
        }

        @Override
        public Object instantiateItem(ViewGroup container, int position)
        {
            int[] ids = new int[]{R.id.tab1, R.id.tab2};
            int id = 0;
            id = ids[position];
            // TODO: Implement this method
            return findViewById(id);
        }

        @Override
        public CharSequence getPageTitle(int position)
        {
            // TODO: Implement this method
            return titles.get(position);
        }

        private List<String> titles;
        public MyAdapter(List<String> str)
        {
            titles = str;
        }
	}

	private void doUpdateLayout() {
		SharedPreferences prefs = mConfig.getPrefsPrivate();

		boolean isRunning = SkStatus.isTunnelActive();
		int tunnelType = prefs.getInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SSH_DIRECT);

		setStarterButton(starterButton, this);

		//dentro de doLayout()
		TelephonyManager telephonyManager = ((TelephonyManager) getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE));
		String simOperatorName = telephonyManager.getSimOperatorName();
		String RegionSim = telephonyManager.getSimCountryIso();

		NombreOperador = (TextView) findViewById(R.id.operador);
		NombreOperador.setText(simOperatorName + "(" + RegionSim.toUpperCase() + ")");

		textstatus = (TextView) findViewById(R.id.textonline);
	}


	private synchronized void doSaveData() {
		try {
			SharedPreferences prefs = mConfig.getPrefsPrivate();
			SharedPreferences.Editor edit = prefs.edit();

			edit.apply();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

    private int mainposition() {
        SharedPreferences prefs = mConfig.getPrefsPrivate();
        return prefs.getInt("LastSelectedServer", 0);
    }

	// loadserverdata

	private void loadServerData() {
		try {
			int pos1 = mainposition();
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
			String HardwareID = android.provider.Settings.Secure.getString(
					getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);

			if (mConfig.getUserOrHwid()) {
				mConfig.setUserOrHwid(true);
				edit.putString(Settings.USUARIO_KEY, HardwareID);
				edit.putString(Settings.SENHA_KEY, config.passw);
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
				Mtds.setText("SSH DIRECTO");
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
				Mtds.setText("SSH PROXY");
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
				Mtds.setText("SSL TUNEL");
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
				Mtds.setText("PAY+SSL");
				edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, false);
				edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_PAY_SSL);
				edit.putString(Settings.SERVIDOR_KEY, ssh_server);
				edit.putString(Settings.SERVIDOR_PORTA_KEY, ssl_port);
				edit.putString(Settings.CUSTOM_PAYLOAD_KEY, payload);
				edit.putString(Settings.CUSTOM_SNI, sni);
			}

			// SLOW DIRECT
			if (slow) {
				Mtds.setText("SLOWDNS");
				edit.putString(Settings.CHAVE_KEY, chaveKey);
				edit.putString(Settings.NAMESERVER_KEY, serverNameKey);
				edit.putString(Settings.DNS_KEY, dnsKey);
				edit.putString(Settings.SERVIDOR_KEY, ssh_server);
				edit.putString(Settings.SERVIDOR_PORTA_KEY, ssh_port);
				edit.putBoolean(Settings.PROXY_USAR_DEFAULT_PAYLOAD, true);
				edit.putInt(Settings.TUNNELTYPE_KEY, Settings.bTUNNEL_TYPE_SLOWDNS);
			}

			edit.apply();

		} catch (Exception e) {
			SkStatus.logInfo(e.getMessage());
		}
	}
	private void modovip(boolean isstart) {

		mConfig.setUserOrHwid(true);
		if (!isstart) {


		}
	}


	private void modopobre(boolean isstart) {
		mConfig.setUserOrHwid(false);

		if (!isstart) {
			//StyleableToast.makeText(this, "USER PASS ON", Toast.LENGTH_LONG, R.style.mytoast).show();
			mConfig.getPrefsPrivate().edit().putString(Settings.USUARIO_KEY, "").apply();
			mConfig.getPrefsPrivate().edit().putString(Settings.SENHA_KEY, "").apply();
		}

	}

	public void putomandarinsniffmodovipnew(){
		SharedPreferences prefs= mConfig.getPrefsPrivate();
		SharedPreferences.Editor edit = prefs.edit();
		if (mConfig.getUserOrHwid()==true) {
			modovip(true);
//lolmandarin
		}else{


			modopobre(true);

		}
	}

	private void updateConfig(final boolean isOnCreate) {


		new ConfigUpdate(this, new ConfigUpdate.OnUpdateListener() {
			@Override
			public void onUpdateListener(String result) {
				try {
					if (!result.contains("Error on getting data")) {
						String json_data = AESCrypt.decrypt(config.PASSWORD, result);
						if (isNewVersion(json_data)) {
							newUpdateDialog(result);
						} else {
							if (!isOnCreate) {
								noUpdateDialog();
							}
						}
					} else if(result.contains("Error on getting data") && !isOnCreate){
						errorUpdateDialog(result);
					}
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}).start(isOnCreate);
	}
	private void Changelogs(){
		LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		View inflate = inflater.inflate(R.layout.nota, (ViewGroup) null);
		AlertDialog.Builder builer = new AlertDialog.Builder(this);
		builer.setView(inflate);
		TextView ms = inflate.findViewById(R.id.message);
		ImageView bubu = inflate.findViewById(R.id.positiveTxt);
		ms.setText(this.config.geNote());
		final AlertDialog alert = builer.create();
		alert.setCanceledOnTouchOutside(false);
		alert.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		alert.getWindow().setGravity(Gravity.CENTER);
		alert.getWindow().getAttributes().windowAnimations = R.style.dialog;
		alert.show();
		bubu.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				try
				{
					alert.dismiss();
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}

			}});

		alert.show();
	}

	private void newupdateonoff(String ver) {
		checkUser();
		View inflate = ((LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE)).inflate(R.layout.nuevodiagmandarin, (ViewGroup) null);
		AlertDialog.Builder builder = new AlertDialog.Builder(this);
		builder.setView(inflate);
		android.preference.PreferenceManager.getDefaultSharedPreferences(this);
		iconomandarin = (ImageView) inflate.findViewById(R.id.icon);
		titulomandarin = (TextView) inflate.findViewById(R.id.title);
		this.messages = (TextView) inflate.findViewById(R.id.message);
		TextView positivetxt = (TextView) inflate.findViewById(R.id.positiveTxt);
		TextView negativetxt = (TextView) inflate.findViewById(R.id.negativeTxt);
		negativetxt.setText("Importar Json");
		positivetxt.setText("En Linea");
		iconomandarin.setImageResource(R.drawable.ic_launcher);
		titulomandarin.setText("Panel De Actualizacion");
		String ja= "Version Actual: " + ver;
		messages.setText(ja);
		final AlertDialog create = builder.create();
		create.setCancelable(true);
		create.getWindow().setBackgroundDrawable(new ColorDrawable(0));
		create.getWindow().setGravity(17);
		create.show();
		((CardView) inflate.findViewById(R.id.positiveBtn)).setOnClickListener(new View.OnClickListener() {

			@Override
			public void onClick(View p1) {
				updateConfig(false);
			}
		});
		((CardView) inflate.findViewById(R.id.negativeBtn)).setOnClickListener(new View.OnClickListener() {
			public void onClick(View view) {
				offlineUpdate();
			}
		});

	}
	private boolean isNewVersion(String result) {
		try {
			String current = config.getVersion();
			String update = new JSONObject(result).getString("Version");
			return config.versionCompare(update, current);
		} catch (JSONException e) {
			e.printStackTrace();
		}
		return false;
	}

	private void clearz()
	{
		nops = new SweetAlertDialog(LatamMainActivity.this, SweetAlertDialog.WARNING_TYPE);
		nops.setTitleText("Advertencia !!");
		nops.setContentText("¿Está seguro de borrar los datos de la aplicación, incluidas las actualizaciones de configuración? Haga clic en Aceptar para continuar");
		nops.setCancelText("CANCELAR");
		nops.setConfirmText("ACEPTAR");
		nops.showCancelButton(true);
		nops.setCancelClickListener(new SweetAlertDialog.OnSweetClickListener() {
			@Override
			public void onClick(SweetAlertDialog sDialog) {
				nops.cancel();
			}
		});
		nops.setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {
			@Override
			public void onClick(SweetAlertDialog sDialog) {
				try {
					// clearing app data
					String packageName = getApplicationContext().getPackageName();
					Runtime runtime = Runtime.getRuntime();
					runtime.exec("pm clear "+packageName);

				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		});
		nops.show();
	}
	public void borrardatosmandarin(View view){
		clearz();

	}
	private InstallStateUpdatedListener installUpdatelistener = new InstallStateUpdatedListener()
	{
		@Override
		public void onStateUpdate(InstallState state) {
			if(state.installStatus() == InstallStatus.DOWNLOADED)
			{
				showCompleterUpdate();
			}
		}
	};
	private void showCompleterUpdate()
	{
		Snackbar snacks = Snackbar.make(findViewById(android.R.id.content), "New app is ready!",
				Snackbar.LENGTH_INDEFINITE);
		snacks.setAction("Install", new View.OnClickListener()
		{
			@Override
			public void onClick(View view) {
				mAppUpdateManager.completeUpdate();
			}
		});
		snacks.setActionTextColor(Color.parseColor("#ffffff"));
		snacks.show();
	}

	private void newUpdateDialog(final String result) throws JSONException, GeneralSecurityException{
		if(mAppUpdateManager != null) mAppUpdateManager.unregisterListener(installUpdatelistener);
		checkUser();
		String json_data = AESCrypt.decrypt(config.PASSWORD, result);
		String newvr = new JSONObject(json_data).getString("Version");
		config = new ConfigUtil(this);

		LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		View inflate = inflater.inflate(R.layout.alert_newversion, (ViewGroup) null);
		AlertDialog.Builder builer = new AlertDialog.Builder(this);
		builer.setView(inflate);

		ImageView iv = inflate.findViewById(R.id.icon);
		TextView title = inflate.findViewById(R.id.title);
		TextView msone = inflate.findViewById(R.id.msone);
		TextView mstwo = inflate.findViewById(R.id.mstwo);
		TextView mstrhee = inflate.findViewById(R.id.mstrhee);
		TextView msfor = inflate.findViewById(R.id.msfor);
		TextView msfive = inflate.findViewById(R.id.msfive);
		TextView positivetxt = inflate.findViewById(R.id.positiveTxt);
		LinearLayout positivebtn = inflate.findViewById(R.id.positiveBtn);
		iv.setImageResource(R.drawable.update);
		title.setText("Nueva actualizacion !!");
		msone.setText("actualizacion disponible, deseas descargar la nueva actualizacion de servidores");
		mstwo.setText("version actual");
		mstrhee.setText(config.getVersion());
		msfor.setText("nueva version:");
		msfive.setText(newvr);
		//positivetxt.setText("Actualizar");
		final AlertDialog alert = builer.create();
		alert.setCanceledOnTouchOutside(true);
		alert.setCancelable(true);
		alert.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		alert.getWindow().setGravity(Gravity.CENTER);
		alert.getWindow().getAttributes().windowAnimations = R.style.dialog;
		positivebtn.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				alert.dismiss();
				try
				{
					File file = new File(getFilesDir(), "Config.json");
					OutputStream out = new FileOutputStream(file);
					out.write(result.getBytes());
					out.flush();
					out.close();
					config.invalidateCache();
					config.preload();
					restart_app();
				}
				catch (Exception e)
				{
					e.printStackTrace();
				}
			}});
		alert.show();
	}

	private void noUpdateDialog() {
        new SweetAlertDialog(LatamMainActivity.this, SweetAlertDialog.SUCCESS_TYPE)
            .setTitleText("Todo Bien ,Todo Correcto !")
            .setContentText("Tu Version Es La Mas Reciente")
            .show();
		pDialog.dismiss();
	}

	private void errorUpdateDialog(String error) {
        new SweetAlertDialog(LatamMainActivity.this, SweetAlertDialog.ERROR_TYPE)
            .setTitleText("Error al Actualizar")
            .setContentText("Ocurrio un error al actualizar.\n" +
                            "Nota: si el error continua contacta al desarrollador.")
            .show();
		pDialog.dismiss();
	}

	public void offlineUpdate() {
		Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
		intent.setType("*/*");
		startActivityForResult(intent, PICK_FILE);
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode, Intent data) {
		super.onActivityResult(requestCode, resultCode, data);

		if (requestCode == PICK_FILE)
		{
			if (resultCode == RESULT_OK) {
				try {
					Uri uri = data.getData();
					String intentData = importer(uri);
					//String cipter = AESCrypt.decrypt(ConfigUtil.PASSWORD, intentData);
					File file = new File(getFilesDir(), "Config.json");
					OutputStream out = new FileOutputStream(file);
					out.write(intentData.getBytes());
					out.flush();
					out.close();
					config.invalidateCache();
					config.preload();
					restart_app();
				} catch (IOException e) {
					e.printStackTrace();
				}
			}
		}
	}

	private String importer(Uri uri)
	{
		BufferedReader reader = null;
		StringBuilder builder = new StringBuilder();
		try
		{
			reader = new BufferedReader(new InputStreamReader(getContentResolver().openInputStream(uri)));

			String line = "";
			while ((line = reader.readLine()) != null)
			{
				builder.append(line);
			}
			reader.close();
		}
		catch (IOException e) {e.printStackTrace();}
		return builder.toString();
	}

	private void restart_app() {
		Context context = SocksHttpApp.getApp();
		PackageManager packageManager = context.getPackageManager();
		Intent intent = packageManager.getLaunchIntentForPackage(context.getPackageName());
		ComponentName componentName = intent.getComponent();
		Intent mainIntent = Intent.makeRestartActivityTask(componentName);
		context.startActivity(mainIntent);
		Runtime.getRuntime().exit(0);
	}
	/**
	 * Tunnel SSH
	 */

	public void startOrStopTunnel(Activity activity) {
		if (SkStatus.isTunnelActive()) {
			TunnelManagerHelper.stopSocksHttp(activity);
		}
		else {
			// oculta teclado se vísivel, tá com bug, tela verde
			//Utils.hideKeyboard(activity);

			Settings config = new Settings(activity);

			if (config.getPrefsPrivate()
					.getBoolean(Settings.CONFIG_INPUT_PASSWORD_KEY, false)) {
				if (mConfig.getPrivString(Settings.USUARIO_KEY).isEmpty() ||
						mConfig.getPrivString(Settings.SENHA_KEY).isEmpty()) {
					Toast.makeText(this, R.string.error_userpass_empty, Toast.LENGTH_SHORT)
						.show();
					return;
				}
			}

			Intent intent = new Intent(activity, LaunchVpn.class);
			intent.setAction(Intent.ACTION_MAIN);

			if (config.getHideLog()) {
				intent.putExtra(LaunchVpn.EXTRA_HIDELOG, true);
			}

			activity.startActivity(intent);
		}
	}






	public void setStarterButton(Button starterButton, Activity activity) {
		String state = SkStatus.getLastState();
		boolean isRunning = SkStatus.isTunnelActive();

		if (starterButton != null) {
			int resId;

			SharedPreferences prefsPrivate = new Settings(activity).getPrefsPrivate();

			if (ConfigParser.isValidadeExpirou(prefsPrivate
					.getLong(Settings.CONFIG_VALIDADE_KEY, 0))) {
				resId = R.string.expired;
				starterButton.setEnabled(false);

				if (isRunning) {
					startOrStopTunnel(activity);
				}
			}
			else if (prefsPrivate.getBoolean(Settings.BLOQUEAR_ROOT_KEY, false) &&
					ConfigParser.isDeviceRooted(activity)) {
			   resId = R.string.blocked;
			   starterButton.setEnabled(false);

			   Toast.makeText(activity, R.string.error_root_detected, Toast.LENGTH_SHORT)
					.show();

			   if (isRunning) {
				   startOrStopTunnel(activity);
			   }
			}
			else if (SkStatus.SSH_INICIANDO.equals(state)) {
				resId = R.string.stop;
				starterButton.setEnabled(false);
				serverlayout.setEnabled(false);

                nubenud.setVisibility(View.VISIBLE);
				nubenup.setVisibility(View.VISIBLE);
				nubep.setVisibility(View.GONE);
				nubed.setVisibility(View.GONE);
                stop();
				cambiocolorlayout1.setBackgroundResource(R.drawable.bodymandarinon1);
				cambiocolorlayout.setBackgroundResource(R.drawable.bodymandarinon);

				status.setText(R.string.state_connecting);
                status.setTextColor(Color.parseColor("#ffff7043"));
				//  TastyToast.makeText(getApplicationContext(), "CONECTANDO", TastyToast.LENGTH_LONG, TastyToast.DEFAULT);
			}
			else if (SkStatus.SSH_PARANDO.equals(state)) {
				resId = R.string.state_stopping;
				starterButton.setEnabled(false);
                stop();
			}else if (SkStatus.SSH_DESCONECTADO.equals(state)){
				resId = R.string.start;
				starterButton.setEnabled(true);
				serverlayout.setEnabled(true);

				cambiocolorlayout1.setBackgroundResource(R.drawable.bg_body);
				cambiocolorlayout.setBackgroundResource(R.drawable.bodymandarin);

                nubenud.setVisibility(View.VISIBLE);
							nubenup.setVisibility(View.VISIBLE);
							nubep.setVisibility(View.GONE);
							nubed.setVisibility(View.GONE);

				stop();

				            showInterstitial();
				status.setText(R.string.state_disconnected);
                status.setTextColor(Color.parseColor("#FFFF0000"));
				//  TastyToast.makeText(getApplicationContext(), "DESCONECTADO", TastyToast.LENGTH_LONG, TastyToast.ERROR);

				}else {
				resId = isRunning ? R.string.stop : R.string.start;
				starterButton.setEnabled(true);
			}

			starterButton.setText(resId);
		}
	}



	@Override
    public void onPostCreate(Bundle savedInstanceState, PersistableBundle persistentState) {
        super.onPostCreate(savedInstanceState, persistentState);
        if (mDrawerPanel.getToogle() != null)
			mDrawerPanel.getToogle().syncState();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        if (mDrawerPanel.getToogle() != null)
			mDrawerPanel.getToogle().onConfigurationChanged(newConfig);
    }

	private boolean isMostrarSenha = false;

	@Override
	public void onClick(View p1)
	{
		SharedPreferences prefs = mConfig.getPrefsPrivate();

		int clickId = p1.getId();
		if (clickId == R.id.activity_starterButtonMain) {
				doSaveData();
				if (!SkStatus.isTunnelActive()) {
					loadServerData();
				}
				startOrStopTunnel(this);
				start();
				loadServer1();


                if (SkStatus.isTunnelActive()) {


                    new SweetAlertDialog(LatamMainActivity.this, SweetAlertDialog.WARNING_TYPE)
                   //     .setTitleText("NO HAY VIRUS")
                     //   .setConfirmText("MINIMIZAR")
                      //  .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener()
						{


                            public void onClick(SweetAlertDialog sweetAlertDialog)
                            {
                                // TODO: Implement this method
                                TunnelManagerHelper.stopSocksHttp(LatamMainActivity.this);

                                sweetAlertDialog.dismiss();

                            }};


                        ;




                }
                else {

             //   showTweaks();

                }
				loadServer1();
		}
	}

	@Override
	public void onCheckedChanged(RadioGroup p1, int p2)
	{
	}

	public void about(View view){
		Intent aboutIntent = new Intent(this, AboutActivity.class);
		startActivity(aboutIntent);

	}
	 public void updatemandarin(View p1) {
		 newupdateonoff(config.getVersion());
	 }
	 public void timeaddsmandarin(View view){

		 LayoutInflater inflater = (LayoutInflater) getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		 View inflate = inflater.inflate(R.layout.tiempoaddmandarin, (ViewGroup) null);
		 AlertDialog.Builder builer = new AlertDialog.Builder(this);
		 builer.setView(inflate);
		 ImageView iv = inflate.findViewById(R.id.icon);
		 ImageView av = inflate.findViewById(R.id.icontwo);
		 TextView title = inflate.findViewById(R.id.title);
		 TextView ms = inflate.findViewById(R.id.mensajeone);
		 LinearLayout btnd = inflate.findViewById(R.id.positivBtn);
		 TextView btn = inflate.findViewById(R.id.positivTxt);
		 iv.setImageResource(R.drawable.ic_launcher);
		 av.setImageResource(R.drawable.adsreloj);
		 title.setText("Ve un Anuncio Y Reclama Mas Tiempo");
		 ms.setText("NOTA: No agreges más de 24 horas Quizas en una Actualizacion pierdas el tiempo acomulado \n\n Mirar los Anuncios es de Forma Voluntaria");
		 btn.setText("Agregar Tiempo");
		 final AlertDialog alert = builer.create();
		 alert.setCanceledOnTouchOutside(true);
		 alert.setCancelable(true);
		 alert.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
		 alert.getWindow().getAttributes().windowAnimations = R.style.dialog;

		 btnd.setOnClickListener(new View.OnClickListener() {
			 @Override
			 public void onClick(View v) {
	TastyToast.makeText(getApplicationContext(), "Cargando Anuncio", TastyToast.LENGTH_LONG, TastyToast.SUCCESS);

				 loadAd();
				 loadRewardedAd();

				 alert.dismiss();

			 }
		 });

		 alert.show();


	 }


	@Override
    public void updateState(final String state, String msg, int localizedResId, final ConnectionStatus level, Intent intent)
    {
        mHandler.post(new Runnable() {
                @Override
                public void run() {
                    doUpdateLayout();
                    if (SkStatus.isTunnelActive()){

							if (level.equals(ConnectionStatus.LEVEL_CONNECTED)){
							serverlayout.setEnabled(false);
							status.setText("Conectado");
				            status.setTextColor(Color.GREEN);

							start();
				            showInterstitial();

							nubenud.setVisibility(View.GONE);
							nubenup.setVisibility(View.GONE);
							nubep.setVisibility(View.VISIBLE);
							nubed.setVisibility(View.VISIBLE);


						}
					}
}
				});

			switch (state) {
				case SkStatus.SSH_CONECTADO:
					// carrega ads banner
					if (adsBannerView != null && TunnelUtils.isNetworkOnline(LatamMainActivity.this)) {
						adsBannerView.setAdListener(new AdListener() {
								@Override
								public void onAdLoaded() {
									if (adsBannerView != null && !isFinishing()) {
										adsBannerView.setVisibility(View.VISIBLE);

										loadServer1();
										starterButton.setBackgroundDrawable(getDrawable(R.drawable.btnprendido));

				            showInterstitial();




                            }
                        }


            });

		switch (state) {
			case SkStatus.SSH_CONECTADO:
				// carrega ads banner
				if (adsBannerView != null && TunnelUtils.isNetworkOnline(LatamMainActivity.this)) {
					adsBannerView.setAdListener(new AdListener() {
						@Override
						public void onAdLoaded() {
							if (adsBannerView != null && !isFinishing()) {
								adsBannerView.setVisibility(View.VISIBLE);

							}
						}
					});

				}


			break;
		}
	}
	}
	}


	/**
	 * Recebe locais Broadcast
	 */

	private BroadcastReceiver mActivityReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action == null)
                return;

            if (action.equals(UPDATE_VIEWS) && !isFinishing()) {
				setMainView();
			}else if (action.equals(OPEN_LOGS)) {
				vp.setCurrentItem(1, true);
			}

        }
    };


	@Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		if (mDrawerPanel.getToogle() != null && mDrawerPanel.getToogle().onOptionsItemSelected(item)) {
            return true;
        }

		// Menu Itens
		int itemId = item.getItemId();
		if (itemId == R.id.update) {

				loading();
				updateConfig(false);

				loadServer1();
		} else if (itemId == R.id.viewnewuserpass) {
				Changelogs();
		} else if (itemId == R.id.miSettings) {
				if (TunnelUtils.isActiveVpn(this)) {
					Toast.makeText(LatamMainActivity.this, "Opcion Bloqueada \nPrimero Desactiva El Vpn", Toast.LENGTH_SHORT).show();
				} else {
					Intent intentSettings = new Intent(this, ConfigGeralActivity.class);
					//intentSettings.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					startActivity(intentSettings);
				}
		} else if (itemId == R.id.logi) {
				if (TunnelUtils.isActiveVpn(this)) {
					Toast.makeText(LatamMainActivity.this, "Opcion Bloqueada \nPrimero Desactiva El Vpn", Toast.LENGTH_SHORT).show();
				} else {
					askForPW(R.string.password);
				}
		} else if (itemId == R.id.borrartodomandarin) {
				clearz();
		} else if (itemId == R.id.miExit) {
				if (Build.VERSION.SDK_INT >= 16) {
					finishAffinity();
				}

				System.exit(0);
		}

		return super.onOptionsItemSelected(item);
	}
/**
	@Override
	public void onBackPressed() {

		if (mDrawerPanel.getDrawerLayout().isDrawerOpen(GravityCompat.START)) {
            mDrawerPanel.getDrawerLayout().closeDrawers();
        }
		else {
			// mostra opção para sair
			showExitDialog();
		}
	}**/



	@Override
	public void onBackPressed()
	{
		new SweetAlertDialog(LatamMainActivity.this, SweetAlertDialog.WARNING_TYPE)
            .setTitleText(getString(R.string.attention))
            .setContentText(getString(R.string.alert_exit))
            .setConfirmText(getString(R.string.exit))
            .setConfirmClickListener(new SweetAlertDialog.OnSweetClickListener() {

                @Override
                public void onClick(SweetAlertDialog sweetAlertDialog)
                {
                    // TODO: Implement this method

                    exitAll();

                }})
            .setCancelText(getString(R.string.minimize))
			.showCancelButton(true)
            .setCancelClickListener(new SweetAlertDialog.OnSweetClickListener(){

                @Override
                public void onClick(SweetAlertDialog sweetAlertDialog)
                {
                    // TODO: Implement this method
                    Intent startMain = new Intent(Intent.ACTION_MAIN);
                    startMain.addCategory(Intent.CATEGORY_HOME);
                    startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(startMain);
                }


            })

            .show();
	}

	 private void checkNetwork()
	 {
       ConnectivityManager connManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo mWifi = connManager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
       NetworkInfo mMobile = connManager.getNetworkInfo(ConnectivityManager.TYPE_MOBILE);

       if (mWifi.isConnected())
       {
	        toolbar_main.setSubtitle("WIFI: "+TunnelUtils.getLocalIpAddress());
		 toolbar_main.setSubtitleTextAppearance(this, R.style.Toolbar_SubTitleText);

       } else if (mMobile.isConnected()) {

			toolbar_main.setSubtitle("DATOS: "+TunnelUtils.getLocalIpAddress());
		 toolbar_main.setSubtitleTextAppearance(this, R.style.Toolbar_SubTitleText);

       } else {
			toolbar_main.setSubtitle("NO HAY INTERNET");
		 toolbar_main.setSubtitleTextAppearance(this, R.style.Toolbar_SubTitleText);
       }
	}

	private void updateHeaderCallback() {
		DataTransferStats dataTransferStats = StatisticGraphData.getStatisticData().getDataTransferStats();
		bytes_in.setText(dataTransferStats.byteCountToDisplaySize(dataTransferStats.getTotalBytesReceived(), false));
		bytes_out.setText(dataTransferStats.byteCountToDisplaySize(dataTransferStats.getTotalBytesSent(), false));
	}

	@Override
    public void onResume() {
        super.onResume();

	//	setSpinner();
		putomandarinsniffmodovipnew();

		if (DEBUG_ADS) {
			showInterstitial();
		}

		if (!mTimerEnabled){
			resumeTime(); // resume time
			mAppUpdateManager.getAppUpdateInfo().addOnSuccessListener(new OnSuccessListener<AppUpdateInfo>()
			{
				@Override
				public void onSuccess(AppUpdateInfo result) {
					if(result.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS)
					{
						try {
							mAppUpdateManager.startUpdateFlowForResult(result, AppUpdateType.IMMEDIATE, LatamMainActivity.this,
									RC_APP_UPDATE);

						} catch (IntentSender.SendIntentException e) {}}
				}
			});
		}


		new Timer().schedule(new TimerTask()
			{
				@Override
				public void run()
				{
					runOnUiThread(new Runnable()
						{
							@Override
							public void run()
							{
								updateHeaderCallback();
								checkNetwork();
								// TODO: Implement this method
							}
						});
					// TODO: Implement this method
				}
			}, 0,1000);


		SkStatus.addStateListener(this);

		if (adsBannerView != null) {
			adsBannerView.resume();
		}
    }

	@Override
	protected void onPause()
	{
		super.onPause();

		doSaveData();

		SkStatus.removeStateListener(this);

		if (adsBannerView != null) {
			adsBannerView.pause();
		}
	}

	@Override
	protected void onDestroy()
	{
		super.onDestroy();

		LocalBroadcastManager.getInstance(this)
			.unregisterReceiver(mActivityReceiver);

		if (adsBannerView != null) {
			adsBannerView.destroy();
		}
	}


	/**
	 * DrawerLayout Listener
	 */

	/**
	 * Utils
	 */

	private void askForPW(final int type) {
		AlertDialog.Builder dialog = new AlertDialog.Builder(this);
		dialog.setTitle(R.string.title_auth);

		//  dialog.setMessage(R.string.auth_message);
		//dialog.setOnCancelListener();

		@SuppressLint("InflateParams")
		final View userpwlayout = getLayoutInflater()
				.inflate(R.layout.userpass, null, false);

        /**
        * DAME VPS WEY :V
        **/

		((EditText) userpwlayout.findViewById(R.id.username)).setText(mConfig.getPrivString(Settings.USUARIO_KEY));
		((EditText) userpwlayout.findViewById(R.id.password)).setText(mConfig.getPrivString(Settings.SENHA_KEY));
		((Switch) userpwlayout.findViewById(R.id.save_password)).setChecked(true);
		((ImageButton) userpwlayout.findViewById(R.id.show_password)).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				isMostrarSenha = !isMostrarSenha;
				if (isMostrarSenha) {
					((EditText) userpwlayout.findViewById(R.id.password)).setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
					((ImageButton) userpwlayout.findViewById(R.id.show_password)).setImageDrawable(ContextCompat.getDrawable(LatamMainActivity.this, R.drawable.ic_visibility_off_black_24dp));
				}
				else {
					((EditText) userpwlayout.findViewById(R.id.password)).setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
					((ImageButton) userpwlayout.findViewById(R.id.show_password)).setImageDrawable(ContextCompat.getDrawable(LatamMainActivity.this, R.drawable.ic_visibility_black_24dp));
				}
			}
		});
		dialog.setView(userpwlayout);

		dialog.setPositiveButton(android.R.string.ok,
				new DialogInterface.OnClickListener() {

					private static final int START_VPN_PROFILE = 0;

					private String mTransientAuthPW;
					@Override
					public void onClick(DialogInterface dialog, int which) {

						if (type == R.string.password) {
							SharedPreferences.Editor edit = mConfig.getPrefsPrivate().edit();

							String mUsername = ((EditText) userpwlayout.findViewById(R.id.username)).getText().toString();

							edit.putString(Settings.USUARIO_KEY, mUsername);

							String pw = ((EditText) userpwlayout.findViewById(R.id.password)).getText().toString();
							if (((Switch) userpwlayout.findViewById(R.id.save_password)).isChecked()) {
								edit.putString(Settings.SENHA_KEY, pw);
							} else {
								edit.remove(Settings.SENHA_KEY);
								mTransientAuthPW = pw;
							}

							edit.apply();
						}

						if (mTransientAuthPW != null)
							PasswordCache.setCachedPassword(null, PasswordCache.AUTHPASSWORD, mTransientAuthPW);

					}

				});
		dialog.setNegativeButton(android.R.string.cancel,
				new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {

						//finish();
					}
				});

		dialog.create().show();
	}



	public static void updateMainViews(Context context) {
		Intent updateView = new Intent(UPDATE_VIEWS);
		LocalBroadcastManager.getInstance(context)
			.sendBroadcast(updateView);
	}

	public void showExitDialog() {
		AlertDialog dialog = new AlertDialog.Builder(this).
			create();
		dialog.setTitle(getString(R.string.attention));
		dialog.setMessage(getString(R.string.alert_exit));

		dialog.setButton(DialogInterface.BUTTON_POSITIVE, getString(R.
				string.exit),
			new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which)
				{
					exitAll();
				}
			}
		);

		dialog.setButton(DialogInterface.BUTTON_NEGATIVE, getString(R.
				string.minimize),
			new DialogInterface.OnClickListener() {
				@Override
				public void onClick(DialogInterface dialog, int which) {
					// minimiza app
					Intent startMain = new Intent(Intent.ACTION_MAIN);
					startMain.addCategory(Intent.CATEGORY_HOME);
					startMain.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
					startActivity(startMain);
				}
			}
		);

		dialog.show();
	}



    public void setMainView() {
        try {
            JSONObject object = config.getServer(mainposition());
            if (object == null) {
                return;
            }
            String nombre = object.optString("Name", "");
            String info = object.optString("sInfo", "");
            servername.setText(nombre);
            if (info.isEmpty()) {
                serverinfo.setText(getString(R.string.app_name));
            } else {
                serverinfo.setText(info);
            }

            if (Mtds != null) {
                if (object.optBoolean("isDirect", false)) {
                    Mtds.setText("SSH DIRECTO");
                } else if (object.optBoolean("isInject", false)) {
                    Mtds.setText("SSH PROXY");
                } else if (object.optBoolean("isSSL", false)) {
                    Mtds.setText("SSL TUNEL");
                } else if (object.optBoolean("isPayloadSSL", false)) {
                    Mtds.setText("PAY+SSL");
                } else if (object.optBoolean("isSlow", false)) {
                    Mtds.setText("SLOWDNS");
                }
            }

            setImagen(serverimage, object.optString("FLAG", ""));

        } catch (Exception e) {

        }
    }

    public void setImagen(ImageView im, String nameo) throws Exception {
        InputStream inputStream = getAssets().open("flags/" + nameo + ".png");
		im.setImageDrawable(Drawable.createFromStream(inputStream, nameo + ".png"));
	}

	//Final
	private void loadServer1() {
		new Thread(new Runnable(){
			public void run(){
				final ArrayList<String> urls=new ArrayList<String>();
				try {
					//AQUI VAI A URL DO SEU SERVER COM OS ONLINE
					int pos1 = mainposition();

					String usersonline = config.getServersArray().getJSONObject(pos1).getString(putoelqueloamandarin);
					Thread.sleep(1*1000);
					URL url = new URL(usersonline);
					//URL url = new URL("http://seuip:8888/server/online");

					HttpURLConnection conn=(HttpURLConnection) url.openConnection();
					conn.setConnectTimeout(3000);

					BufferedReader in = new BufferedReader(new InputStreamReader(conn.getInputStream()));

					String str;
					while ((str = in.readLine()) != null) {
						urls.add(str);
					}
					in.close();
				} catch (Exception e) {
					Log.d("MyTag",e.toString());
				}

				LatamMainActivity.this.runOnUiThread(new Runnable(){
					public void run(){

						try{
							//TENTA OBTER INFOS
							final String nomedoserver = "";

							final String onlineservergree = "User-On-line" + getColoredSpanned1((urls.get(0)) ,"#ffffff");
							final String onlineserverorang = "User-On-line " + getColoredSpanned1((urls.get(0)) ,"#f8757f");
							final String onlineserverre = "User-On-line " + getColoredSpanned1((urls.get(0)) ,"#975433");


							final String onlineservergreen = "User-On-line " + getColoredSpanned1((urls.get(0))  ,"#00ff00");
							final String onlineserverorange = "User-On-line " + getColoredSpanned1((urls.get(0)) ,"#0000ff");
							final String onlineserverred = "User-On-line " + getColoredSpanned1((urls.get(0)) ,"#FF0000");
							//SETA INFOS
							int onlines = Integer.parseInt((urls.get(0)));

							if (onlines <=20){
								textstatus.setText(Html.fromHtml(nomedoserver+" "+onlineservergree));

							}
							if (onlines >=50){
								textstatus.setText(Html.fromHtml(nomedoserver+" "+onlineserverorang));

							}
							if (onlines >=100){
								textstatus.setText(Html.fromHtml(nomedoserver+" "+onlineserverre));
							}


							if (onlines <=29){
								textstatus.setText(Html.fromHtml(nomedoserver+" "+onlineservergreen));

							}
							if (onlines >=30){
								textstatus.setText(Html.fromHtml(nomedoserver+" "+onlineserverorange));

							}
							if (onlines >=70){
								textstatus.setText(Html.fromHtml(nomedoserver+" "+onlineserverred));
							}


						} catch (Exception e) {
							e.printStackTrace();
							//SETA TEXTVIEW COM ERRO
							final String nomedoserver = "";
							final String erroinfo = getColoredSpanned1("","#0256a4");

							textstatus.setText(Html.fromHtml(nomedoserver+" "+erroinfo));


						}


					}
				});
			}
		}).start();
	}



	private String getColoredSpanned1(String text, String color) {
		String input = "<font color=" + color + ">" + text + "</font>";
		return input;
	}

	private static PackageInfo getAppInfo(Context context) {
		try {
			return context.getPackageManager().getPackageInfo(context.getPackageName(), 0);
		} catch (PackageManager.NameNotFoundException e) {
			return null;
		}
	}

	private void requestNotificationPermission() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
			if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
					!= PackageManager.PERMISSION_GRANTED) {
				ActivityCompat.requestPermissions(this,
						new String[]{Manifest.permission.POST_NOTIFICATIONS},
						RC_NOTIFICATION_PERMISSION);
			}
		}
	}

	private void exitAll() {
		if (TunnelUtils.isActiveVpn(this)) {
			TunnelManagerHelper.stopSocksHttp(this);
		}
		if (Build.VERSION.SDK_INT >= 16) {
			finishAffinity();
		} else {
			finish();
		}
		System.exit(0);
	}

}
