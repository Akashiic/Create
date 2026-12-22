#version 120

uniform sampler2D shapes;
uniform vec2 pixel;

varying vec2 place;

// Marca os pontos em que a silhueta começa ou acaba. A cor de dentro fica mesmo onde não há borda: ao alargar, é ela que
// clareia o lado de dentro do contorno, como no original.
void main() {
    vec4 here = texture2D(shapes, place);
    vec3 color = here.rgb * here.a;
    float change = 0.0;
    for (int side = 0; side < 4; side++) {
        float way = side < 2 ? -1.0 : 1.0;
        vec2 step = mod(float(side), 2.0) < 0.5 ? vec2(way, 0.0) : vec2(0.0, way);
        vec4 near = texture2D(shapes, place + step * pixel);
        color += near.rgb * near.a;
        change += abs(near.a - here.a);
    }
    change = min(change, 1.0);
    gl_FragColor = vec4(color / 5.0, change);
}
