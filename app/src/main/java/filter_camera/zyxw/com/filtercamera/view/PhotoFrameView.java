/*
 * Created by Yumenosuke Koukata on 6/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.view;

import android.content.Context;
import android.util.AttributeSet;
import android.util.Log;

import java.util.Random;

import filter_camera.zyxw.com.filtercamera.R;
import filter_camera.zyxw.com.filtercamera.application.ApplicationProcess;
import filter_camera.zyxw.com.filtercamera.application.Gender;
import filter_camera.zyxw.com.filtercamera.application.Generation;

/**
 * @author yumenosuke-k
 * @since 2017/06/23
 */

public class PhotoFrameView extends android.support.v7.widget.AppCompatImageView {
	public PhotoFrameView(Context context) {
		super(context);
		init();
	}

	public PhotoFrameView(Context context, AttributeSet attrs) {
		super(context, attrs);
		init();
	}

	public PhotoFrameView(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		init();
	}

	private void init() {
		setScaleType(ScaleType.FIT_CENTER);
		if (isInEditMode()) {
			setRandomImage();
		} else {
			updateImage();
		}
	}

	public void updateImage() {
		ApplicationProcess applicationProcess = ApplicationProcess.sharedProcess();
		setImage(applicationProcess.getGender(), applicationProcess.getGeneration());
	}

	private void setRandomImage() {
		Random r = new Random();
		setImage(r.nextBoolean() ? Gender.Man : Gender.Woman, r.nextBoolean() ? Generation.Adult : Generation.Child);
	}

	private void setImage(Gender gender, Generation generation) {
		setVisibility(VISIBLE);
		switch (gender) {
			case Man:
				switch (generation) {
					case Adult:
						setImageResource(R.drawable.adult_boy);
						break;
					case Child:
						setImageResource(R.drawable.child_boy);
						break;
					default:
						Log.e(getClass().getSimpleName(), "no generation selected.");
						setVisibility(INVISIBLE);
						break;
				}
				break;
			case Woman:
				switch (generation) {
					case Adult:
						setImageResource(R.drawable.adult_girl);
						break;
					case Child:
						setImageResource(R.drawable.child_girl);
						break;
					default:
						Log.e(getClass().getSimpleName(), "no generation selected.");
						setVisibility(INVISIBLE);
						break;
				}
				break;
			default:
				Log.e(getClass().getSimpleName(), "no gender selected.");
				setVisibility(INVISIBLE);
				break;
		}
	}

}
