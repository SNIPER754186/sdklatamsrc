package com.latamdex.http.activities;

import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import androidx.appcompat.widget.Toolbar;

import com.dexvpn.versiondos.R;

import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.gms.ads.AdView;
import com.latamdex.ultrasshservice.tunnel.TunnelUtils;
import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;

public class AboutActivity extends BaseActivity
{
	private AdView adsBannerView;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_about);
		Toolbar toolbar = findViewById(R.id.toolbar);
		LinearLayout src = findViewById(R.id.credits);
		LinearLayout developer = findViewById(R.id.developer);
		toolbar.setTitle(getString(R.string.app_name));
		setSupportActionBar(toolbar);
		getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		TextView appinfo = findViewById(R.id.appVersion);
		adsBannerView = (AdView) findViewById(R.id.adBannerSecondView);
		

		// carrega anúncio
		if (TunnelUtils.isNetworkOnline(this)) {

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
		}

		try {
			PackageInfo info = getPackageManager().getPackageInfo(getPackageName(),0);
			appinfo.setText(info.versionCode + "(" + info.versionName + ")");
		} catch (PackageManager.NameNotFoundException e) {

		}



		src.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/gatesccn"));
				startActivity(intent);
			}
		});


		developer.setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://t.me/gatesccn"));
				startActivity(intent);
			}
		});
	}

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		if (item.getItemId() == android.R.id.home) {
			finish();
		}
		return super.onOptionsItemSelected(item);
	}
	public void whatsapphome(View view){
		Uri uri = Uri.parse("https://t.me/THEGODFATHERIAM");
		Intent intent = new Intent(Intent.ACTION_VIEW, uri);
		startActivity(intent);
	}
@Override
protected void onResume()
{
	// TODO: Implement this method
	super.onResume();

	if (adsBannerView != null) {
		adsBannerView.resume();
	}
}

	@Override
	protected void onPause()
	{
		// TODO: Implement this method
		super.onPause();

		if (adsBannerView != null) {
			adsBannerView.pause();
		}
	}

	@Override
	protected void onDestroy()
	{
		// TODO: Implement this method
		super.onDestroy();

		if (adsBannerView != null) {
			adsBannerView.destroy();
		}
	}

}