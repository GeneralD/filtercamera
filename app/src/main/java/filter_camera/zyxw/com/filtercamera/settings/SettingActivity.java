/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.settings;

import android.os.Bundle;
import android.os.Handler;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.text.InputFilter;
import android.text.Spanned;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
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
import okhttp3.Response;

/**
 * @author yumenosuke-k
 * @since 2017/05/24
 */
public class SettingActivity extends AppCompatActivity {
	@BindView(R.id.settings_ip_edit_text)
	EditText ipEditText;
	@BindView(R.id.settings_focus_checkbox)
	CheckBox focusCheckbox;
	@BindView(R.id.settings_focus_seekber)
	SeekBar focusSeekber;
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

	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_settings);
		ButterKnife.bind(this);

		Settings settings = Settings.sharedSettings(this);
		ipEditText.setText(settings.ip, TextView.BufferType.EDITABLE);
		focusCheckbox.setChecked(settings.autoFocus);
		focusSeekber.setProgress(settings.focus);
		exposureCheckbox.setChecked(settings.autoExpose);
		exposureSeekbar.setProgress(settings.expose);
		colorCheckbox.setChecked(settings.autoColor);
		redSeekbar.setProgress(settings.red);
		greenSeekbar.setProgress(settings.green);
		blueSeekbar.setProgress(settings.blue);

		// set filter to let it accept user input only its format is [ip]:[port]
		ipEditText.setFilters(new InputFilter[]{new InputFilter() {
			@Override
			public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
				if (end > start) {
					String destTxt = dest.toString();
					String resultingTxt = destTxt.substring(0, dstart) +
							source.subSequence(start, end) +
							destTxt.substring(dend);
					if (!resultingTxt.matches("^\\d{1,3}(\\.(\\d{1,3}(\\.(\\d{1,3}(\\.(\\d{1,3})?)?)?)?)?)?"))
						return "";
					else {
						String[] splits = resultingTxt.split("\\.");
						for (int i = 0; i < splits.length; i++) if (Integer.valueOf(splits[i]) > 255) return "";
					}
				}
				return null;
			}
		}});
	}

	@OnClick(R.id.settings_check_button)
	public void checkIP(View view) {
		final Handler handler = new Handler();
		String url = String.format("http://%s/add_photo.php", ipEditText.getText());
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

	@OnClick(R.id.settings_ok_button)
	public void close(View view) {
		Settings settings = Settings.sharedSettings(this);
		settings.ip = ipEditText.getText().toString();
		settings.focus = focusSeekber.getProgress();
		settings.autoFocus = focusCheckbox.isChecked();
		settings.expose = exposureSeekbar.getProgress();
		settings.autoExpose = exposureCheckbox.isChecked();
		settings.red = redSeekbar.getProgress();
		settings.green = greenSeekbar.getProgress();
		settings.blue = blueSeekbar.getProgress();
		settings.autoColor = colorCheckbox.isChecked();
		settings.save(this);

		finish();
	}

}
