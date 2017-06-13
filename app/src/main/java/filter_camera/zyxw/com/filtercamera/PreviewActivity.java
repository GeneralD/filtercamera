/*
 * Created by Yumenosuke Koukata on 6/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera;

import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.app.AppCompatActivity;
import android.widget.ImageView;

import butterknife.BindView;
import butterknife.ButterKnife;
import butterknife.OnClick;

/**
 * @author yumenosuke-k
 * @since 2017/06/13
 */

public class PreviewActivity extends AppCompatActivity {

	@BindView(R.id.preview_background_image_view)
	ImageView backgroundImageView;

	@Override
	protected void onCreate(@Nullable Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_preview);
		ButterKnife.bind(this);
	}

	@OnClick(R.id.preview_man_button)
	public void onPreviewManButtonClicked() {
	}

	@OnClick(R.id.preview_woman_button)
	public void onPreviewWomanButtonClicked() {
	}

	@OnClick(R.id.preview_retry_button)
	public void onPreviewRetryButtonClicked() {
	}

	@OnClick(R.id.preview_send_to_server_button)
	public void onPreviewSendToServerButtonClicked() {
	}
}

