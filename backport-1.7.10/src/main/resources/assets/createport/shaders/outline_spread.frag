#version 120

uniform sampler2D edges;
uniform vec2 pixel;

varying vec2 place;

// Média da cor de cinco pontos em linha. A opacidade é somada pela metade, para o contorno não sumir ao alargar.
void main() {
    vec4 sum = vec4(0.0);
    for (int i = -2; i <= 2; i++) sum += texture2D(edges, place + pixel * float(i));
    gl_FragColor = vec4(sum.rgb / 5.0, min(sum.a / 2.0, 1.0));
}
