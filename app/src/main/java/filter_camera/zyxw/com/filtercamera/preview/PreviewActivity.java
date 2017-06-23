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
import android.os.Handler;
import android.support.annotation.Nullable;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseAndStringRequestListener;
import com.androidnetworking.interfaces.UploadProgressListener;
import com.kaopiz.kprogresshud.KProgressHUD;

import java.io.File;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.CompletedActivity;
import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.application.ApplicationProcess;
import filter_camera.zyxw.com.filtercamera.application.Gender;
import filter_camera.zyxw.com.filtercamera.application.Generation;
import filter_camera.zyxw.com.filtercamera.settings.Settings;
import okhttp3.Response;

/**
 * @author yumenosuke-k
 * @since 2017/06/13
 */

public class PreviewActivity extends Activity implements OnCapturedFrameSavedCallback.OnSavingImageCompletedListener {

	public static final String INTENT_EXTRA_NAME_FINISHED_PHOTO_PATH = "finished photo path";
	@BindView(R.id.preview_result_image_view)
	OverPanImageView resultImageView;

	@BindView(R.id.preview_background_image_view)
	ImageView backgroundImageView;
	@BindView(R.id.preview_man_button)
	ImageButton previewManButton;
	@BindView(R.id.preview_woman_button)
	ImageButton previewWomanButton;

	private Settings settings;
	private ApplicationProcess appProcess;

	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_preview);
		ButterKnife.bind(this);

		settings = Settings.sharedSettings(this);
		appProcess = ApplicationProcess.sharedProcess();

		ApplicationProcess applicationProcess = ApplicationProcess.sharedProcess();
		Bitmap bitmap = applicationProcess.getPhoto();
		assert bitmap != null;

		resultImageView.setImageBitmap(bitmap);

		// set OnFrameCapturedCallback
		OnCapturedFrameSavedCallback frameCapturedCallback = new OnCapturedFrameSavedCallback(this, "temp2", this);
		frameCapturedCallback.setHandler(new Handler());
		resultImageView.setOnFrameCapturedCallback(frameCapturedCallback);

		resultImageView.setOverPanFactor(1.2f);
		resultImageView.setMinZoomLevel(.8f);
	}

	@OnClick(R.id.preview_retry_button)
	public void onPreviewRetryButtonClicked() {
		finish();
	}

	@OnClick(R.id.preview_man_button)
	public void onPreviewManButtonClicked() {
		previewManButton.setEnabled(false);
		previewWomanButton.setEnabled(true);
		appProcess.setGender(Gender.Man);
	}

	@OnClick(R.id.preview_woman_button)
	public void onPreviewWomanButtonClicked() {
		previewManButton.setEnabled(true);
		previewWomanButton.setEnabled(false);
		appProcess.setGender(Gender.Woman);
	}

	@OnClick(R.id.preview_send_to_server_button)
	public void onPreviewSendToServerButtonClicked() {
		if (appProcess.getGender() == Gender.None || appProcess.getGeneration() == Generation.None) {
			Toast.makeText(this, R.string.message_tell_gender, Toast.LENGTH_LONG).show();
			return;
		}
		resultImageView.captureFrame();
	}

	@Override
	public void onCompleted(final File path, boolean success) {
		final Context context = this;
		final String url = String.format("http://%s/add_photo.php", settings.ip);

		final KProgressHUD hud = KProgressHUD.create(context)
				.setStyle(KProgressHUD.Style.ANNULAR_DETERMINATE)
				.setLabel("Please Wait")
				.setDetailsLabel("Uploading")
				.setCancellable(false)
				.show();

		AndroidNetworking.upload(url)
				.addMultipartFile(getString(R.string.key_file_photo), path)
				.addMultipartParameter(appProcess.getGender().postKey(), appProcess.getGender().postValue().toString())
				.addMultipartParameter(appProcess.getGeneration().postKey(), appProcess.getGeneration().postValue().toString())
				.build()
				.setUploadProgressListener(new UploadProgressListener() {
					@Override
					public void onProgress(long bytesUploaded, long totalBytes) {
//						Log.v(getClass().getSimpleName(), String.format("upload progress: %d/%d (%d%%)", bytesUploaded, totalBytes, 100 * bytesUploaded / totalBytes));
						hud.setMaxProgress((int) (totalBytes / 1024L)).setProgress((int) (bytesUploaded / 1024L));
					}
				}).getAsOkHttpResponseAndString(new OkHttpResponseAndStringRequestListener() {
			@Override
			public void onResponse(Response okHttpResponse, String response) {
				hud.dismiss();
				Intent intent = new Intent(context, CompletedActivity.class).putExtra(INTENT_EXTRA_NAME_FINISHED_PHOTO_PATH, path);
				startActivity(intent);
			}

			@Override
			public void onError(ANError anError) {
				anError.printStackTrace();
				hud.dismiss();
				Toast.makeText(context, anError.getMessage(), Toast.LENGTH_LONG).show();
			}
		});

	}
}

