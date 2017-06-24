/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.settings;

import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.view.View;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.OkHttpResponseListener;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;
import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.view.Ipv4AddressEditText;
import okhttp3.Response;

/**
 * @author yumenosuke-k
 * @since 2017/05/24
 */
public class SettingActivity extends AppCompatActivity {
	@BindView(R.id.settings_ip_edit_text)
	Ipv4AddressEditText ipAddressEditText;
//	@BindView(R.id.settings_focus_checkbox)
//	CheckBox focusCheckbox;
//	@BindView(R.id.settings_focus_seekber)
//	SeekBar focusSeekbar;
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
//		focusCheckbox.setChecked(settings.autoFocus);
//		focusSeekbar.setProgress(settings.focus);
		exposureCheckbox.setChecked(settings.autoExpose);
		exposureSeekbar.setProgress(settings.expose);
		colorCheckbox.setChecked(settings.autoColor);
		redSeekbar.setProgress(settings.red);
		greenSeekbar.setProgress(settings.green);
		blueSeekbar.setProgress(settings.blue);
	}

	@Override
	protected void onPause() {
		super.onPause();

		settings.ip = ipAddressEditText.getText().toString();
//		settings.focus = focusSeekbar.getProgress();
//		settings.autoFocus = focusCheckbox.isChecked();
		settings.expose = exposureSeekbar.getProgress();
		settings.autoExpose = exposureCheckbox.isChecked();
		settings.red = redSeekbar.getProgress();
		settings.green = greenSeekbar.getProgress();
		settings.blue = blueSeekbar.getProgress();
		settings.autoColor = colorCheckbox.isChecked();
		settings.save(this);
	}

	@OnClick(R.id.settings_ok_button)
	public void close(View view) {
		finish();
	}

	@OnClick(R.id.settings_check_button)
	public void checkIP(View view) {
		final Handler handler = new Handler();
		String url = String.format("http://%s/add_photo.php", ipAddressEditText.getText());
		AndroidNetworking.get(url).build().getAsOkHttpResponse(new OkHttpResponseListener() {
			@Override
			public void onResponse(final Response response) {
				handler.post(new Runnable() {
					@Override
					public void run() {
						if (response.isSuccessful()) {
							Toast.makeText(getApplicationContext(), "Connection to the address has NO problem.", Toast.LENGTH_SHORT).show();
						} else {
							Toast.makeText(getApplicationContext(), "Connection to the address has a problem.", Toast.LENGTH_SHORT).show();
						}
					}
				});
			}

			@Override
			public void onError(ANError anError) {
				Toast.makeText(getApplicationContext(), "Connection to the address has a problem.", Toast.LENGTH_SHORT).show();
			}
		});
	}

}
