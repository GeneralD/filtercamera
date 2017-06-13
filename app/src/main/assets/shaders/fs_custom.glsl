precision mediump float;

uniform sampler2D s_Texture;
uniform vec2 u_TextureSize;
uniform vec4 color;
uniform float exposure;
varying vec2 v_TextureCoord;

void main() {
	vec3 tex = texture2D(s_Texture, v_TextureCoord).rgb;

	// Exposure tone mapping
    vec3 mapped = vec3(1.0) - exp(-tex * exposure);

    // Gamma correction
    const float gamma = 2.2;
    mapped = pow(mapped, vec3(1.0 / gamma));

    float x = v_TextureCoord.x - 0.5;
    float y = v_TextureCoord.y - 0.5;
    bool in_Circle = (x * x) / 0.25 + (y * y) / 0.25 <= 1.0;

    // Color
	if(in_Circle) {
        gl_FragColor = vec4(mapped, 1.0) * color;
    } else {
        gl_FragColor = vec4(0.0, 0.0, 0.0, 0.0);
    }
}
