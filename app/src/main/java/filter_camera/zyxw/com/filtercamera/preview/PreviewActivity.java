/*
 * Created by Yumenosuke Koukata on 6/22/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.preview;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.View;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseAndStringRequestListener;
import com.androidnetworking.interfaces.UploadProgressListener;
import com.irozon.sneaker.Sneaker;
import com.kaopiz.kprogresshud.KProgressHUD;

import net.protyposis.android.spectaculum.PipelineResolution;
import net.protyposis.android.spectaculum.effects.NoEffect;

import java.io.File;
import java.util.concurrent.TimeUnit;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.CompletedActivity;
import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.application.ApplicationProcess;
import filter_camera.zyxw.com.filtercamera.application.Gender;
import filter_camera.zyxw.com.filtercamera.application.Generation;
import filter_camera.zyxw.com.filtercamera.settings.Settings;
import filter_camera.zyxw.com.filtercamera.spectaculum.CustomFilterEffect;
import filter_camera.zyxw.com.filtercamera.view.OverPanImageView;
import filter_camera.zyxw.com.filtercamera.view.PhotoFrameView;
import okhttp3.OkHttpClient;
import okhttp3.Response;

/**
 * @author yumenosuke-k
 * @since 2017/06/13
 */

public class PreviewActivity extends Activity implements OnCapturedFrameSavedCallback.OnSavingImageCompletedListener {

	private static final int EFFECT_INDEX_NO_EFFECT = 0;
	private static final int EFFECT_INDEX_CUSTOM_FILTER_EFFECT = 1;

	private static final long UPLOAD_CONNECTION_TIMEOUT_SECONDS = 5;
	private static final long UPLOAD_WRITING_TIMEOUT_SECONDS = 20;

	@BindView(R.id.preview_result_image_view)
	OverPanImageView resultImageView;
	@BindView(R.id.preview_background_image_view)
	PhotoFrameView photoFrameView;

	private KProgressHUD hud;

	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_preview);
		ButterKnife.bind(this);

		resultImageView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
			@Override
			public void onLayoutChange(View v, int left, int top, int right, int bottom, int oldLeft, int oldTop, int oldRight, int oldBottom) {
				photoFrameView.setLayoutParams(v.getLayoutParams());
			}
		});

		resultImageView.setPipelineResolution(PipelineResolution.VIEW);
		resultImageView.setOnFrameCapturedCallback(new OnCapturedFrameProcessedCallback(this, "temp2", this));
		resultImageView.setOverPanFactor(1.2f);
		resultImageView.setMinZoomLevel(.8f);

		// add filter effects
		Settings settings = Settings.sharedSettings(this);
		CustomFilterEffect customFilterEffect = new CustomFilterEffect(settings);
		resultImageView.addEffect(new NoEffect(), customFilterEffect);
		resultImageView.selectEffect(EFFECT_INDEX_CUSTOM_FILTER_EFFECT);

		// set image
		ApplicationProcess appProcess = ApplicationProcess.sharedProcess();
		Bitmap bitmap = appProcess.getPhoto();
		assert bitmap != null;
		try {
			resultImageView.setImageBitmap(bitmap);
		} catch (IllegalArgumentException e) {
			e.printStackTrace();
		}
	}

	@Override
	protected void onPause() {
		super.onPause();
		resultImageView.onPause();
	}

	@Override
	protected void onResume() {
		super.onResume();
		resultImageView.onResume();

		// update parameters
		resultImageView.selectEffect(EFFECT_INDEX_NO_EFFECT);
		resultImageView.selectEffect(EFFECT_INDEX_CUSTOM_FILTER_EFFECT);
	}

	@OnClick(R.id.preview_retry_button)
	public void onPreviewRetryButtonClicked() {
		finish();
	}

	@OnClick(R.id.preview_send_to_server_button)
	public void onPreviewSendToServerButtonClicked() {
		ApplicationProcess appProcess = ApplicationProcess.sharedProcess();
		if (appProcess.getGender() == Gender.None || appProcess.getGeneration() == Generation.None) {
			Toast.makeText(this, R.string.message_tell_gender, Toast.LENGTH_LONG).show();
			return;
		}

		if (hud != null) return;
		hud = KProgressHUD.create(this)
				.setStyle(KProgressHUD.Style.ANNULAR_DETERMINATE)
				.setLabel("Please Wait")
				.setDetailsLabel("Uploading")
				.setCancellable(false)
				.setMaxProgress(100)
				.show();

		resultImageView.captureFrame();
	}

	@Override
	public void onCompleted(final File path, boolean success) {
		final Context context = this;
		final Settings settings = Settings.sharedSettings(this);
		final ApplicationProcess appProcess = ApplicationProcess.sharedProcess();
		final String url = String.format(getString(R.string.url_upload_destination), settings.ip);

		OkHttpClient okHttpClient = new OkHttpClient().newBuilder()
				.connectTimeout(UPLOAD_CONNECTION_TIMEOUT_SECONDS, TimeUnit.SECONDS)
				.writeTimeout(UPLOAD_WRITING_TIMEOUT_SECONDS, TimeUnit.SECONDS)
				.build();
		AndroidNetworking.upload(url)
				.addMultipartFile("theFile", path)
				.addMultipartParameter(appProcess.getGender().postKey(), appProcess.getGender().postValue().toString())
				.addMultipartParameter(appProcess.getGeneration().postKey(), appProcess.getGeneration().postValue().toString())
				.addMultipartParameter("cameraGroup", String.valueOf(settings.cameraGroup))
				.setOkHttpClient(okHttpClient)
				.build()
				.setUploadProgressListener(new UploadProgressListener() {
					@Override
					public void onProgress(long bytesUploaded, long totalBytes) {
						int percentage = (int) (100 * bytesUploaded / totalBytes);
//						Log.v(getClass().getSimpleName(), String.format("upload progress: %d/%d (%d%%)", bytesUploaded, totalBytes, percentage));
						hud.setProgress(percentage);
					}
				}).getAsOkHttpResponseAndString(new OkHttpResponseAndStringRequestListener() {
			@Override
			public void onResponse(Response okHttpResponse, String response) {
				hud.dismiss();
				hud = null;

				String s = response.replaceAll("(\r|\n)", "");
				if ("1".equals(s)) {
					runOnUiThread(new Runnable() {
						@Override
						public void run() {
							Intent intent = new Intent(context, CompletedActivity.class).setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP).putExtra("is ok", true);
							startActivity(intent);
							appProcess.releasePhoto();
						}
					});
				} else {
					Sneaker.with(PreviewActivity.this)
							.setTitle(getString(R.string.message_upload_failed))
							.setMessage(String.format(getString(R.string.message_server_responded), s))
							.setHeight(130) // ViewGroup.LayoutParams.WRAP_CONTENT works as ViewGroup.LayoutParams.MATCH_PARENT
							.setDuration(5000)
							.autoHide(true)
							.sneakError();
				}
			}

			@Override
			public void onError(ANError anError) {
				hud.dismiss();
				hud = null;

				Sneaker.with(PreviewActivity.this)
						.setTitle(getString(R.string.message_upload_failed))
						.setMessage(anError.getMessage())
						.setHeight(130) // ViewGroup.LayoutParams.WRAP_CONTENT works as ViewGroup.LayoutParams.MATCH_PARENT
						.setDuration(5000)
						.autoHide(true)
						.sneakError();
				anError.printStackTrace();
			}
		});

	}
}

