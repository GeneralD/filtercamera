/*
 * Created by Yumenosuke Koukata on 7/13/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.view;

import android.content.Context;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Spanned;
import android.util.AttributeSet;
import android.view.View;

/**
 * @author yumenosuke-k
 * @since 2017/07/13
 */

public class CameraGroupEditText extends android.support.v7.widget.AppCompatEditText implements View.OnFocusChangeListener, InputFilter {
	private static final int DEFAULT_VALUE = 1;

	public CameraGroupEditText(Context context) {
		super(context);
		init();
	}

	public CameraGroupEditText(Context context, AttributeSet attrs) {
		super(context, attrs);
		init();
	}

	public CameraGroupEditText(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		init();
	}

	private void init() {
		if (isInEditMode()) {
			setSampleText();
		} else {
			setRawInputType(InputType.TYPE_CLASS_NUMBER);
			setMaxLines(1);
			setOnFocusChangeListener(this);
			setFilters(new InputFilter[]{this});
		}
	}

	@Override
	public void onFocusChange(View v, boolean hasFocus) {
		String text = getText().toString();
		if ("".equals(text)) setText(String.valueOf(DEFAULT_VALUE));
	}

	@Override
	public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
		try {
			int input = Integer.parseInt(dest.toString() + source.toString());
			if (isInRange(1, 9, input))
				return null; // min value should be 1 because user can't start typing
		} catch (NumberFormatException e) {
		}
		return "";
	}

	private boolean isInRange(int min, int max, int n) {
		return max > min ? n >= min && n <= max : n >= max && n <= min;
	}

	private void setSampleText() {
		setText("1");
	}
}
