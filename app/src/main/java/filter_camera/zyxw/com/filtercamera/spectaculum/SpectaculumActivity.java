/*
 * Created by Yumenosuke Koukata on 6/12/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.spectaculum;

import android.content.Intent;
import android.os.Bundle;
import android.support.v7.app.AppCompatActivity;

import net.protyposis.android.spectaculum.effects.NoEffect;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.settings.SettingActivity;
import filter_camera.zyxw.com.filtercamera.settings.Settings;

public class SpectaculumActivity extends AppCompatActivity {

	private static final int EFFECT_INDEX_NO_EFFECT = 0;
	private static final int EFFECT_INDEX_CUSTOM_FILTER_EFFECT = 1;

	@BindView(R.id.camera_spectaculum_view)
	CustomCameraView cameraView;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_spectaculum);
		ButterKnife.bind(this);

		cameraView.setOnFrameCapturedCallback(new MyOnFrameCapturedCallback(this, "temp.png"));
		cameraView.setSoundEffectsEnabled(true);

		// add filter effects
		Settings settings = Settings.sharedSettings(getApplicationContext());
		CustomFilterEffect customFilterEffect = new CustomFilterEffect(settings);
		cameraView.addEffect(new NoEffect(), customFilterEffect);
		cameraView.selectEffect(EFFECT_INDEX_CUSTOM_FILTER_EFFECT);
	}

	@Override
	protected void onPause() {
		super.onPause();
		cameraView.onPause();
	}

	@Override
	protected void onResume() {
		super.onResume();
		cameraView.onResume();

		// update parameters
		cameraView.selectEffect(EFFECT_INDEX_NO_EFFECT);
		cameraView.selectEffect(EFFECT_INDEX_CUSTOM_FILTER_EFFECT);

		cameraView.updateFocusMode();
	}

	@OnClick(R.id.camera_setting_button)
	public void onCameraSettingButtonClicked() {
		Intent intent = new Intent(this, SettingActivity.class);
		startActivity(intent);
	}

	@OnClick(R.id.camera_capture_button)
	public void onCameraCaptureButtonClicked() {
		cameraView.captureFrame();
	}
}
