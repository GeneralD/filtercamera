/*
 * Created by Yumenosuke Koukata on 6/12/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.spectaculum;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.os.Handler;
import android.util.Log;
import android.view.View;

import net.protyposis.android.spectaculum.PipelineResolution;
import net.protyposis.android.spectaculum.SpectaculumView;
import net.protyposis.android.spectaculum.effects.NoEffect;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.application.ApplicationProcess;
import filter_camera.zyxw.com.filtercamera.preview.PreviewActivity;
import filter_camera.zyxw.com.filtercamera.settings.SettingActivity;
import filter_camera.zyxw.com.filtercamera.settings.Settings;
import filter_camera.zyxw.com.filtercamera.view.ForceScaleCameraView;
import filter_camera.zyxw.com.filtercamera.view.PhotoFrameView;

public class SpectaculumActivity extends Activity {

	private static final int EFFECT_INDEX_NO_EFFECT = 0;
	private static final int EFFECT_INDEX_CUSTOM_FILTER_EFFECT = 1;

	@BindView(R.id.camera_spectaculum_view)
	ForceScaleCameraView cameraView;
	@BindView(R.id.camera_background_image_view)
	PhotoFrameView photoFrameView;

	private Settings settings;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
//		setContentView(R.layout.activity_spectaculum);
		setContentView(R.layout.activity_spectaculum);
		ButterKnife.bind(this);

		settings = Settings.sharedSettings(this);

		cameraView.setPipelineResolution(PipelineResolution.VIEW);
		cameraView.setTouchEnabled(true);

		// when frame captured, call next activity from main thread.
		final Handler handler = new Handler();
		cameraView.setOnFrameCapturedCallback(new SpectaculumView.OnFrameCapturedCallback() {
			@Override
			public void onFrameCaptured(Bitmap bitmap) {
				ApplicationProcess process = ApplicationProcess.sharedProcess();
				process.setPhoto(bitmap);
				handler.post(new Runnable() {
					@Override
					public void run() {
						Intent intent = new Intent(SpectaculumActivity.this, PreviewActivity.class);
						startActivity(intent);
					}
				});
			}
		});

		// add filter effects
		CustomFilterEffect customFilterEffect = new CustomFilterEffect(settings);
		cameraView.addEffect(new NoEffect(), customFilterEffect);
		cameraView.selectEffect(EFFECT_INDEX_CUSTOM_FILTER_EFFECT);

		cameraView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
			@Override
			public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
				photoFrameView.setLayoutParams(v.getLayoutParams());
			}
		});
	}

	@Override
	protected void onPause() {
		super.onPause();

		storeZoom();

		cameraView.onPause();
	}

	@Override
	protected void onResume() {
		super.onResume();

		cameraView.onResume();

		forceRestoreZoom(5, 500);

		// update parameters
		cameraView.selectEffect(EFFECT_INDEX_NO_EFFECT);
		cameraView.selectEffect(EFFECT_INDEX_CUSTOM_FILTER_EFFECT);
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

	private void storeZoom() {
		float zoom = cameraView.getZoomLevel();
		settings.zoomLevel = zoom;
		settings.save(this);
	}

	private void restoreZoom() {
		float zoom = Math.max(.25f, Math.min(settings.zoomLevel, 4f));
		cameraView.setZoom(zoom);

	}

	private void forceRestoreZoom(final int times, final long interval) {
		if (times == 0) {
			Log.v(getClass().getSimpleName(), "pulsing to request zoom ended.");
			return;
		}
		new Handler().postDelayed(new Runnable() {
			@Override
			public void run() {
				restoreZoom();
				forceRestoreZoom(times - 1, interval);
			}
		}, interval);
	}
}
