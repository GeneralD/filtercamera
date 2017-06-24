/*
 * Created by Yumenosuke Koukata on 6/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.view;

import android.annotation.SuppressLint;
import android.content.Context;
import android.text.InputFilter;
import android.text.InputType;
import android.text.Spanned;
import android.util.AttributeSet;

/**
 * @author yumenosuke-k
 * @since 2017/06/24
 */

public class Ipv4AddressEditText extends android.support.v7.widget.AppCompatEditText implements InputFilter {
	public Ipv4AddressEditText(Context context) {
		super(context);
		init();
	}

	public Ipv4AddressEditText(Context context, AttributeSet attrs) {
		super(context, attrs);
		init();
	}

	public Ipv4AddressEditText(Context context, AttributeSet attrs, int defStyleAttr) {
		super(context, attrs, defStyleAttr);
		init();
	}

	private void init() {
		if (isInEditMode()) {
			setSampleText();
		} else {
			setRawInputType(InputType.TYPE_CLASS_NUMBER);
			setFilters(new InputFilter[]{this});
		}
	}

	@Override
	public CharSequence filter(CharSequence source, int start, int end, Spanned dest, int dstart, int dend) {
		if (start >= end) return null;

		// set filter to let it accept user input only its format is [ip]:[port]
		String destTxt = dest.toString();
		String resultingTxt = destTxt.substring(0, dstart) +
				source.subSequence(start, end) +
				destTxt.substring(dend);
		if (!resultingTxt.matches("^\\d{1,3}(\\.(\\d{1,3}(\\.(\\d{1,3}(\\.(\\d{1,3}(:(\\d{1,5})?)?)?)?)?)?)?)?"))
			return "";
		else try {
			String[] splits = resultingTxt.split(":");
			if (splits.length > 0) {
				String ip = splits[0];
				String[] numStrs = ip.split("\\.");
				for (String numStr : numStrs) {
					int num = Integer.valueOf(numStr);
					if (num > 255) return "";
				}
			}
			if (splits.length > 1) {
				String portStr = splits[1];
				int port = Integer.valueOf(portStr);
				if (port > 65535) return "";
			}
		} catch (NumberFormatException e) {
			return "";
		}

		return null;
	}

	@SuppressLint("SetTextI18n")
	private void setSampleText() {
		setText("192.168.10.1:8888");
	}
}
