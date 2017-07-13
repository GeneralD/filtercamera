/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.settings;

import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;

import com.irozon.sneaker.Sneaker;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.R;

/**
 * @author yumenosuke-k
 * @since 2017/05/24
 */
public class SettingActivity extends AppCompatActivity {

	@BindView(R.id.settings_ip_edit_text)
	EditText ipAddressEditText;
	@BindView(R.id.settings_exposure_checkbox)
	CheckBox exposureCheckbox;
	@BindView(R.id.settings_exposure_seekbar)
	SeekBar exposureSeekbar;
	@BindView(R.id.settings_color_checkbox)
	CheckBox colorCheckbox;
	@BindView(R.id.settings_red_seekbar)
	SeekBar redSeekbar;
	@BindView(R.id.settings_green_seekbar)
	SeekBar greenSeekbar;
	@BindView(R.id.settings_blue_seekbar)
	SeekBar blueSeekbar;
	@BindView(R.id.settings_image_width_edit_text)
	EditText imageWidthEditText;
	@BindView(R.id.settings_camera_group_edit_text)
	EditText cameraGroupEditText;

	private Settings settings;

	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_settings);
		ButterKnife.bind(this);

		settings = Settings.sharedSettings(this);
	}

	@Override
	protected void onResume() {
		super.onResume();

		ipAddressEditText.setText(settings.ip, TextView.BufferType.EDITABLE);
		exposureCheckbox.setChecked(settings.autoExpose);
		exposureSeekbar.setProgress(settings.expose);
		colorCheckbox.setChecked(settings.autoColor);
		redSeekbar.setProgress(settings.red);
		greenSeekbar.setProgress(settings.green);
		blueSeekbar.setProgress(settings.blue);
		imageWidthEditText.setText(String.valueOf(settings.imageWidth));
		cameraGroupEditText.setText(String.valueOf(settings.cameraGroup));
	}

	@Override
	protected void onPause() {
		super.onPause();

		settings.ip = ipAddressEditText.getText().toString();
		settings.autoExpose = exposureCheckbox.isChecked();
		settings.expose = exposureSeekbar.getProgress();
		settings.autoColor = colorCheckbox.isChecked();
		settings.red = redSeekbar.getProgress();
		settings.green = greenSeekbar.getProgress();
		settings.blue = blueSeekbar.getProgress();
		settings.imageWidth = Integer.parseInt(imageWidthEditText.getText().toString());
		settings.cameraGroup = Integer.parseInt(cameraGroupEditText.getText().toString());
		settings.save(this);
	}

	@OnClick(R.id.settings_ok_button)
	public void close(View view) {
		finish();
	}

	@OnClick(R.id.settings_check_button)
	public void checkIP(View view) {
		String url = String.format(getString(R.string.url_upload_destination), ipAddressEditText.getText());

		new AsyncTask<String, Object, Integer>() {

			@Override
			protected Integer doInBackground(String... params) {
				String urlStr = params[0];
				int status = 0;
				try {
					URL url = new URL(urlStr);
					HttpURLConnection conn = (HttpURLConnection) url.openConnection();
					conn.setConnectTimeout(1000);
					conn.setRequestMethod("HEAD");
					conn.connect();
					status = conn.getResponseCode();
					conn.disconnect();
				} catch (IOException e) {
					e.printStackTrace();
				}
				return status;
			}

			@Override
			protected void onPostExecute(Integer httpURLConnection) {
				boolean isExist = httpURLConnection == HttpURLConnection.HTTP_OK;
				if (isExist) Sneaker.with(SettingActivity.this)
						.setTitle(getString(R.string.title_test_http))
						.setMessage(getString(R.string.message_test_http_success))
						.setHeight(130) // ViewGroup.LayoutParams.WRAP_CONTENT works as ViewGroup.LayoutParams.MATCH_PARENT
						.setDuration(5000)
						.autoHide(true)
						.sneakSuccess();
				else Sneaker.with(SettingActivity.this)
						.setTitle(getString(R.string.title_test_http))
						.setMessage(getString(R.string.message_test_http_failure))
						.setHeight(130)
						.setDuration(5000)
						.autoHide(true)
						.sneakError();
			}
		}.execute(url);
	}
}
