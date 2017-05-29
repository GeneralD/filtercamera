/*
 * Created by Yumenosuke Koukata on 5/24/2017.
 * Copyright (c) 2017 ZYXW. All rights reserved.
 */

package filter_camera.zyxw.com.filtercamera.filter;

import android.content.Context;
import android.opengl.GLES20;
import android.support.annotation.FloatRange;

import filter_camera.zyxw.com.filtercamera.MyGLUtils;
import filter_camera.zyxw.com.filtercamera.R;

public class CustomFilter extends CameraFilter {
	private final int program;

	public CustomFilter(Context context) {
		super(context);

		// Build shaders
		program = MyGLUtils.buildProgram(context, R.raw.vertext, R.raw.custom);
	}

	@Override
	protected void finalize() throws Throwable {
		super.finalize();

		GLES20.glDeleteShader(program);
	}

	@Override
	public void onDraw(int cameraTexId, int canvasWidth, int canvasHeight) {
		setupShaderInputs(program,
				new int[]{canvasWidth, canvasHeight},
				new int[]{cameraTexId},
				new int[][]{});

//		Log.v(getClass().getSimpleName(), String.format("exposure(%f), rgb(%f, %f, %f)", parametersListener.exposure(), parametersListener.red(), parametersListener.green(), parametersListener.blue()));

		GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "exposure"), parametersListener.exposure());
		GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "red"), parametersListener.red());
		GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "green"), parametersListener.green());
		GLES20.glUniform1f(GLES20.glGetUniformLocation(program, "blue"), parametersListener.blue());

		GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
	}

	public interface EffectParameterListener {
		@FloatRange(from = 0)
		float exposure();

		@FloatRange(from = 0, to = 1)
		float red();

		@FloatRange(from = 0, to = 1)
		float green();

		@FloatRange(from = 0, to = 1)
		float blue();
	}

	public void setEffectParametersListener(EffectParameterListener parametersListener) {
		this.parametersListener = parametersListener;
	}

	private EffectParameterListener parametersListener = new EffectParameterListener() {
		@Override
		public float exposure() {
			return 1;
		}

		@Override
		public float red() {
			return 1;
		}

		@Override
		public float green() {
			return 1;
		}

		@Override
		public float blue() {
			return 1;
		}
	};
}
