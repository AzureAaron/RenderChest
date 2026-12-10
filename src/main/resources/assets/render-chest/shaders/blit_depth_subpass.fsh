#version 330
#extension GL_ARB_separate_shader_objects : require

layout (input_attachment_index = 0) uniform subpassInput DepthSampler;

layout(location = 0) in vec2 texCoord;

void main() {
	gl_FragDepth = subpassLoad(DepthSampler).r;
}
