package com.latamdex.http;

import android.app.Activity;
import android.app.Application;
import android.app.Application.ActivityLifecycleCallbacks;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.GradientDrawable.Orientation;
import android.os.Bundle;
import android.text.Html;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Lifecycle.Event;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;

import com.dexvpn.versiondos.R;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.admanager.AdManagerAdRequest;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.gms.ads.appopen.AppOpenAd.AppOpenAdLoadCallback;
import com.latamdex.http.activities.ConfigGeralActivity;
import com.latamdex.ultrasshservice.SocksHttpCore;

import java.util.Date;
/**
 * App
 */

public class SocksHttpApp extends Application
		implements ActivityLifecycleCallbacks, LifecycleObserver {
	private static final String TAG = SocksHttpApp.class.getSimpleName();
	public static final String PREFS_GERAL = "SocksHttpGERAL";
	public static final String APP_FLURRY_KEY = "RQQ8J9Q2N4RH827G32X9";
	private static SocksHttpApp mApp;
	private AppOpenAdManager appOpenAdManager;
	private Activity currentActivity;
	private static SharedPreferences sharedPreferences;
	@Override
	public void onCreate() {
		super.onCreate();
		mApp = this;
		SocksHttpCore.init(this, LatamMainActivity.class, ConfigGeralActivity.class);
		this.registerActivityLifecycleCallbacks(this);
		ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
		appOpenAdManager = new AppOpenAdManager();
		MobileAds.initialize(this);
		/** Application class that initializes, loads and show ads when activities change states. */
	}

	@OnLifecycleEvent(Event.ON_START)
	protected void onMoveToForeground() {
		// Show the ad (if available) when the app moves to foreground.
		appOpenAdManager.showAdIfAvailable(currentActivity);
	}

	/** ActivityLifecycleCallback methods. */
	@Override
	public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {}

	@Override
	public void onActivityStarted(@NonNull Activity activity) {
		// An ad activity is started when an ad is showing, which could be AdActivity class from
		// Google
		// SDK or another activity class implemented by a third party mediation partner. Updating
		// the
		// currentActivity only when an ad is not showing will ensure it is not an ad activity, but
		// the
		// one that shows the ad.
		if (!appOpenAdManager.isShowingAd) {
			currentActivity = activity;
		}
	}

	@Override
	public void onActivityResumed(@NonNull Activity activity) {}

	@Override
	public void onActivityPaused(@NonNull Activity activity) {}

	@Override
	public void onActivityStopped(@NonNull Activity activity) {}

	@Override
	public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {}

	@Override
	public void onActivityDestroyed(@NonNull Activity activity) {}

	/**
	 * Shows an app open ad.
	 *
	 * @param activity the activity that shows the app open ad
	 * @param onShowAdCompleteListener the listener to be notified when an app open ad is complete
	 */
	public void showAdIfAvailable(
			@NonNull Activity activity, @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
		// We wrap the showAdIfAvailable to enforce that other classes only interact with
		// MyApplication
		// class.
		appOpenAdManager.showAdIfAvailable(activity, onShowAdCompleteListener);
	}

	/**
	 * Interface definition for a callback to be invoked when an app open ad is complete (i.e.
	 * dismissed or fails to show).
	 */
	public interface OnShowAdCompleteListener {
		void onShowAdComplete();
	}

	private class AppOpenAdManager {

		private static final String LOG_TAG = "AppOpenAdManager";
		private final String AD_UNIT_ID = "ca-app-pub-3940256099942544/9257395921";
		private AppOpenAd appOpenAd = null;
		private boolean isLoadingAd = false;
		private boolean isShowingAd = false;

		/** Keep track of the time an app open ad is loaded to ensure you don't show an expired ad. */
		private long loadTime = 0;

		/** Constructor. */
		public AppOpenAdManager() {}

		/**
		 * Load an ad.
		 *
		 * @param context the context of the activity that loads the ad
		 */
		private void loadAd(Context context) {
			// Do not load ad if there is an unused ad or one is already loading.
			if (isLoadingAd || isAdAvailable()) {
				return;
			}

			isLoadingAd = true;
			AdManagerAdRequest request = new AdManagerAdRequest.Builder().build();
			AppOpenAd.load(
					context,
					AD_UNIT_ID,
					request,
					new AppOpenAdLoadCallback() {
						/**
						 * Called when an app open ad has loaded.
						 *
						 * @param ad the loaded app open ad.
						 */
						@Override
						public void onAdLoaded(AppOpenAd ad) {
							appOpenAd = ad;
							isLoadingAd = false;
							loadTime = (new Date()).getTime();

							// Log.d(LOG_TAG, "onAdLoaded.");
							// Toast.makeText(MyApplication.this, "onAdLoaded",
							// Toast.LENGTH_SHORT).show();
						}

						/**
						 * Called when an app open ad has failed to load.
						 *
						 * @param loadAdError the error.
						 */
						@Override
						public void onAdFailedToLoad(LoadAdError loadAdError) {
							isLoadingAd = false;
							Log.w(LOG_TAG, "AppOpenAd failed to load: code=" + loadAdError.getCode() + ", message=" + loadAdError.getMessage() + ", domain=" + loadAdError.getDomain());
						}
					});
		}

		/** Check if ad was loaded more than n hours ago. */
		private boolean wasLoadTimeLessThanNHoursAgo(long numHours) {
			long dateDifference = (new Date()).getTime() - loadTime;
			long numMilliSecondsPerHour = 3600000;
			return (dateDifference < (numMilliSecondsPerHour * numHours));
		}

		/** Check if ad exists and can be shown. */
		private boolean isAdAvailable() {
			// Ad references in the app open beta will time out after four hours, but this time
			// limit
			// may change in future beta versions. For details, see:
			// https://support.google.com/admob/answer/9341964?hl=en
			return appOpenAd != null && wasLoadTimeLessThanNHoursAgo(4);
		}

		/**
		 * Show the ad if one isn't already showing.
		 *
		 * @param activity the activity that shows the app open ad
		 */
		private void showAdIfAvailable(@NonNull final Activity activity) {
			showAdIfAvailable(
					activity,
					new OnShowAdCompleteListener() {
						@Override
						public void onShowAdComplete() {
							// Empty because the user will go back to the activity that shows the
							// ad.
						}
					});
		}

		/**
		 * Show the ad if one isn't already showing.
		 *
		 * @param activity the activity that shows the app open ad
		 * @param onShowAdCompleteListener the listener to be notified when an app open ad is complete
		 */
		private void showAdIfAvailable(
				@NonNull final Activity activity,
				@NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
			// If the app open ad is already showing, do not show the ad again.
			if (isShowingAd) {
				// Log.d(LOG_TAG, "The app open ad is already showing.");
				return;
			}

			// If the app open ad is not available yet, invoke the callback then load the ad.
			if (!isAdAvailable()) {
				// Log.d(LOG_TAG, "The app open ad is not ready yet.");
				onShowAdCompleteListener.onShowAdComplete();
				loadAd(activity);
				return;
			}

			Log.d(LOG_TAG, "Will show ad.");

			appOpenAd.setFullScreenContentCallback(
					new FullScreenContentCallback() {
						/** Called when full screen content is dismissed. */
						@Override
						public void onAdDismissedFullScreenContent() {
							// Set the reference to null so isAdAvailable() returns false.
							appOpenAd = null;
							isShowingAd = false;

							// Log.d(LOG_TAG, "onAdDismissedFullScreenContent.");
							// Toast.makeText(activity, "onAdDismissedFullScreenContent",
							// Toast.LENGTH_SHORT).show();

							onShowAdCompleteListener.onShowAdComplete();
							loadAd(activity);
						}

						/** Called when fullscreen content failed to show. */
						@Override
						public void onAdFailedToShowFullScreenContent(AdError adError) {
							appOpenAd = null;
							isShowingAd = false;

							// Log.d(LOG_TAG, "onAdFailedToShowFullScreenContent: " +
							// adError.getMessage());
							// Toast.makeText(activity, "onAdFailedToShowFullScreenContent",
							// Toast.LENGTH_SHORT).show();

							onShowAdCompleteListener.onShowAdComplete();
							loadAd(activity);
						}

						/** Called when fullscreen content is shown. */
						@Override
						public void onAdShowedFullScreenContent() {
							// Log.d(LOG_TAG, "onAdShowedFullScreenContent.");
							// Toast.makeText(activity, "onAdShowedFullScreenContent",
							// Toast.LENGTH_SHORT).show();
						}
					});

			isShowingAd = true;
			appOpenAd.show(activity);
		}
	}

	@Override
	protected void attachBaseContext(Context base) {
		super.attachBaseContext(base);
		//LocaleHelper.setLocale(this);
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		//LocaleHelper.setLocale(this);
	}

   /* private void setModoNoturno(Context context) {
        boolean is = new Settings(context)
            .getModoNoturno().equals("on");

        int night_mode = is ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO;
        AppCompatDelegate.setDefaultNightMode(night_mode);
    }*/

	public static SocksHttpApp getApp() {
		return mApp;
	}
	public static SharedPreferences getSharedPreferences()  {
		return sharedPreferences;
	}
	public static SharedPreferences getDefSharedPreferences()  {
		return sharedPreferences;
	}
	public static void toast(Context contxt, int color, String string){
		LayoutInflater inflater = (LayoutInflater) contxt.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		View inflate = inflater.inflate(R.layout.toast, (ViewGroup) null );
		LinearLayout ll1 = new LinearLayout(contxt);
		Toast llIl = Toast.makeText(contxt,Html.fromHtml(""),Toast.LENGTH_LONG);
		final TextView text1 = (TextView)inflate.findViewById(R.id.textqt);
		final ImageView img = (ImageView)inflate.findViewById(R.id.img);
		final RelativeLayout toastlayout = (RelativeLayout)inflate.findViewById(R.id.toastlayout);
		GradientDrawable var1 = new GradientDrawable();
		final Animation e = AnimationUtils.loadAnimation(contxt,R.anim.grow);
		var1.setColor(contxt.getResources().getColor(color));
		if (color == R.color.red){
			img.setBackgroundResource(R.drawable.err1);

		} else if (color == R.color.colorPrimary){
			img.setBackgroundResource(R.drawable.err);

		} else if (color == R.color.green){
			img.setBackgroundResource(R.drawable.cnt);

		} else {
			img.setBackgroundResource(R.drawable.err);

		}
		var1.setCornerRadius((float)50);
		var1.setOrientation(Orientation.RIGHT_LEFT);
		var1.setStroke(0, Color.parseColor("#ffffff"));
		text1.setText(Html.fromHtml(string));
		ll1.setBackgroundDrawable(var1);
		ll1.addView(inflate);
		toastlayout.setAnimation(e);
		llIl.setView(ll1);
		llIl.show();

	}



}
