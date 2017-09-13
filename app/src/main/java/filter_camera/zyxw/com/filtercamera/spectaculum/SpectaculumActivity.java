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
import android.widget.ImageView;

import com.kaopiz.kprogresshud.KProgressHUD;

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
import filter_camera.zyxw.com.filtercamera.view.MyCameraView;

public class SpectaculumActivity extends Activity {

	private static final int EFFECT_INDEX_NO_EFFECT = 0;
	private static final int EFFECT_INDEX_CUSTOM_FILTER_EFFECT = 1;

	private static final float PICTURE_SIZE_SCALE_BUFFER = 1.3f;

	@BindView(R.id.camera_spectaculum_view)
	MyCameraView cameraView;
	@BindView(R.id.camera_frame_image_view)
	ImageView photoFrameView;

	private KProgressHUD hud;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_spectaculum);
		ButterKnife.bind(this);

		cameraView.setPictureSizeScaleBuffer(PICTURE_SIZE_SCALE_BUFFER);
		cameraView.setPipelineResolution(PipelineResolution.VIEW);
		cameraView.setZoomAndPanEnabled(false);
		cameraView.setTouchFocusEnabled(true);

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
						if (hud != null) hud.dismiss();
						hud = null;
						Intent intent = new Intent(SpectaculumActivity.this, PreviewActivity.class);
						startActivity(intent);
					}
				});
			}
		});

		// add filter effects
		Settings settings = Settings.sharedSettings(this);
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
		cameraView.onPause();
	}

	@Override
	protected void onResume() {
		super.onResume();
		cameraView.onResume();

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
		if (hud != null) {
			Log.w(getClass().getSimpleName(), "Camera has already been ordered to capture.");
			return;
		}
		hud = KProgressHUD.create(this)
				.setStyle(KProgressHUD.Style.SPIN_INDETERMINATE)
				.setLabel("Please Wait")
				.setDetailsLabel("Processing")
				.setCancellable(false)
				.show();
		cameraView.captureFrame();
	}
}
