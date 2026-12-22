#version 120

varying vec2 place;

// O retângulo já chega nas coordenadas da tela, de -1 a 1.
void main() {
    place = gl_MultiTexCoord0.st;
    gl_Position = gl_Vertex;
}
