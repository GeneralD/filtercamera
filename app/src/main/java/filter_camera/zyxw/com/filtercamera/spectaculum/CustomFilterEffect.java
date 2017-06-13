/*
 * Created by Yumenosuke Koukata on 6/12/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.spectaculum;

import android.util.Log;

import net.protyposis.android.spectaculum.effects.FloatParameter;
import net.protyposis.android.spectaculum.effects.ShaderEffect;
import net.protyposis.android.spectaculum.gles.TextureShaderProgram;

import filter_camera.zyxw.com.filtercamera.settings.Settings;

/**
 * @author yumenosuke-k
 * @since 2017/06/09
 */

public class CustomFilterEffect extends ShaderEffect {

	private float mR, mG, mB, mA, mEx;
	private final Settings settings;

	public CustomFilterEffect(String name, Settings settings) {
		super(name);
		this.settings = settings;
	}

	public CustomFilterEffect(Settings settings) {
		super();
		this.settings = settings;
	}

	@Override
	protected TextureShaderProgram initShaderProgram() {
		final CustomFilterShaderProgram filterShader = new CustomFilterShaderProgram();

		mR = settings.autoColor ? 1 : (float) settings.red / 255f;
		mG = settings.autoColor ? 1 : (float) settings.green / 255f;
		mB = settings.autoColor ? 1 : (float) settings.blue / 255f;
		mA = settings.autoColor ? 1 : (float) settings.alpha / 255f;
		mEx = settings.autoExpose ? 1 : (float) Math.pow(10d, ((double) settings.expose - 50d) / 50d); // [10^-1=0.1, 10^1=10]

		Log.d(getClass().getSimpleName(), String.format("(r, g, b, a) = (%.2f, %.2f, %.2f, %.2f)", mR, mG, mB, mA));
		Log.d(getClass().getSimpleName(), String.format("exposure = %.2f", mEx));

		addParameter(new FloatParameter("Red", 0.0f, 1.0f, mR, new FloatParameter.Delegate() {
			@Override
			public void setValue(Float value) {
				mR = value;
				filterShader.setValues(mR, mG, mB, mA, mEx);
			}
		}));
		addParameter(new FloatParameter("Green", 0.0f, 1.0f, mG, new FloatParameter.Delegate() {
			@Override
			public void setValue(Float value) {
				mG = value;
				filterShader.setValues(mR, mG, mB, mA, mEx);
			}
		}));
		addParameter(new FloatParameter("Blue", 0.0f, 1.0f, mB, new FloatParameter.Delegate() {
			@Override
			public void setValue(Float value) {
				mB = value;
				filterShader.setValues(mR, mG, mB, mA, mEx);
			}
		}));
		addParameter(new FloatParameter("Alpha", 0.0f, 1.0f, mA, new FloatParameter.Delegate() {
			@Override
			public void setValue(Float value) {
				mA = value;
				filterShader.setValues(mR, mG, mB, mA, mEx);
			}
		}));

		addParameter(new FloatParameter("Exposure", 0.0f, 1.0f, mEx, new FloatParameter.Delegate() {
			@Override
			public void setValue(Float value) {
				mEx = value;
				filterShader.setValues(mR, mG, mB, mA, mEx);
			}
		}));

		return filterShader;
	}
}
