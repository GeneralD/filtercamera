/*
 * Created by Yumenosuke Koukata on 6/12/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.spectaculum;

import android.opengl.GLES20;
import android.support.annotation.FloatRange;

import net.protyposis.android.spectaculum.gles.GLUtils;
import net.protyposis.android.spectaculum.gles.TextureShaderProgram;

/**
 * @author yumenosuke-k
 * @since 2017/06/09
 */

class CustomFilterShaderProgram extends TextureShaderProgram {

	protected int mColorHandle;
	protected int mExposureHandle;

	public CustomFilterShaderProgram() {
		super("fs_custom.glsl");
//		super("fs_custom_rounded.glsl");

		mColorHandle = GLES20.glGetUniformLocation(mProgramHandle, "color");
		GLUtils.checkError("glGetUniformLocation color");

		mExposureHandle = GLES20.glGetUniformLocation(mProgramHandle, "exposure");
		GLUtils.checkError("glGetUniformLocation exposure");
	}

	public void setValues(@FloatRange(from = 0, to = 1) float red, @FloatRange(from = 0, to = 1) float green, @FloatRange(from = 0, to = 1) float blue, @FloatRange(from = 0, to = 1) float alpha, @FloatRange(from = 0, to = 1) float exposure) {
		use();
		GLES20.glUniform4f(mColorHandle, red, green, blue, alpha);
		GLES20.glUniform1f(mExposureHandle, exposure);
	}
}
