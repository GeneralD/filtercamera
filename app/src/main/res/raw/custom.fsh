precision mediump float;

uniform vec3                iResolution;
uniform float               iGlobalTime;
uniform sampler2D           iChannel0;
varying vec2                texCoord;

uniform float               exposure; // [0,1]

uniform float               red; // [0,1]
uniform float               green; // [0,1]
uniform float               blue; // [0,1]

void mainImage(out vec4 fragColor, in vec2 fragCoord) {
    vec2 uv = fragCoord.xy;
    vec3 tex = texture2D(iChannel0, uv).rgb;
    // Exposure tone mapping
    vec3 mapped = vec3(1.0) - exp(-tex * exposure);
    // Gamma correction
    const float gamma = 2.2;
    mapped = pow(mapped, vec3(1.0 / gamma));
    // Color
    vec3 colored = vec3(mapped.x * red, mapped.y * green, mapped.z * blue);
    // output
    fragColor = vec4(colored, 1.0);
}

void main() {
    mainImage(gl_FragColor, texCoord);
}
