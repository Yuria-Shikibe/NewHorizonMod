attribute vec2 a_position;
attribute vec2 a_texCoord0;

uniform mat4 u_proj;

varying vec2 v_world;
varying vec2 v_uv;

void main(){
    v_world = a_position;
    v_uv = a_texCoord0;
    gl_Position = u_proj * vec4(a_position, 0.0, 1.0);
}
