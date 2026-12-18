package keystrokesmod.enums;

public enum GlslShader {
   GAUSSIAN_BLOOM(
      "#version 120\n\nuniform sampler2D u_diffuse_sampler, u_other_sampler;\nuniform vec2 u_texel_size, u_direction;\nuniform float u_radius, u_kernel[24];\n\nvoid main(void)\n{\n    vec2 uv = gl_TexCoord[0].st;\n    if (u_direction.x == 0.0) {\n        if (texture2D(u_other_sampler, uv).a > 0.0)\n        {\n            discard;\n        }\n    }\n    vec4 kernel = texture2D(u_diffuse_sampler, uv);\n    vec4 pixel_color = kernel * u_kernel[0];\n    pixel_color.rgb *= pixel_color.a;\n    for (int f = 0; f <= u_radius; f++)\n    {\n        vec2 offset = (u_texel_size * u_direction) * f;\n        vec4 left = texture2D(u_diffuse_sampler, uv - offset);\n        vec4 right = texture2D(u_diffuse_sampler, uv + offset);\n        left.rgb *= left.a;\n        right.rgb *= right.a;\n        pixel_color = pixel_color + (left + right) * u_kernel[f];\n    }\n    pixel_color.rgb /= pixel_color.a;\n    gl_FragColor = pixel_color;\n}"
   ),
   KAWASE_BLOOM_DOWN(
      "#version 120\n\nuniform sampler2D inTexture;\nuniform vec2 offset, halfpixel, iResolution;\n\nvoid main() {\n    vec2 uv = gl_FragCoord.xy / iResolution;\n\n    vec4 sum = texture2D(inTexture, uv);\n    sum.rgb *= sum.a;\n    sum *= 4.0;\n    \n    vec4 smp1 = texture2D(inTexture, uv - halfpixel.xy * offset);\n    smp1.rgb *= smp1.a;\n    sum += smp1;\n    \n    vec4 smp2 = texture2D(inTexture, uv + halfpixel.xy * offset);\n    smp2.rgb *= smp2.a;\n    sum += smp2;\n    \n    vec4 smp3 = texture2D(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);\n    smp3.rgb *= smp3.a;\n    sum += smp3;\n    \n    vec4 smp4 = texture2D(inTexture, uv - vec2(halfpixel.x, -halfpixel.y) * offset);\n    smp4.rgb *= smp4.a;\n    sum += smp4;\n    \n    vec4 result = sum / 8.0;\n    gl_FragColor = vec4(result.rgb / result.a, result.a);\n}\n"
   ),
   ELLIPSE(
      "#version 120\n\nuniform vec2 u_size;\nuniform float u_radius;\nuniform vec4 u_color;\n\nvoid main(void)\n{\n    gl_FragColor = vec4(u_color.rgb, u_color.a * smoothstep(1.0, 0.0, length(max((abs(gl_TexCoord[0].st - 0.5) + 0.5) * u_size - u_size + u_radius, 0.0)) - u_radius + 0.5));\n}"
   ),
   KAWASE_BLOOM_UP(
      "#version 120\n\nuniform sampler2D inTexture, textureToCheck;\nuniform vec2 halfpixel, offset, iResolution;\nuniform int check;\n\nvoid main() {\n    vec2 uv = gl_FragCoord.xy / iResolution;\n\n    vec2 offset1 = vec2(-halfpixel.x, 0.0) * offset;\n    vec2 offset2 = vec2(-halfpixel.x, halfpixel.y) * offset;\n    vec2 offset3 = vec2(0.0, halfpixel.y * 2.0) * offset;\n    vec2 offset4 = vec2(halfpixel.x, halfpixel.y) * offset;\n    vec2 offset5 = vec2(halfpixel.x * 2.0, 0.0) * offset;\n    vec2 offset6 = vec2(halfpixel.x, -halfpixel.y) * offset;\n    vec2 offset7 = vec2(0.0, -halfpixel.y * 2.0) * offset;\n    vec2 offset8 = vec2(-halfpixel.x, -halfpixel.y) * offset;\n\n    vec4 sum = texture2D(inTexture, uv + offset1);\n    sum.rgb *= sum.a;\n    vec4 smpl1 = texture2D(inTexture, uv + offset2);\n    smpl1.rgb *= smpl1.a;\n    sum += smpl1 * 2.0;\n    vec4 smp2 = texture2D(inTexture, uv + offset3);\n    smp2.rgb *= smp2.a;\n    sum += smp2;\n    vec4 smp3 = texture2D(inTexture, uv + offset4);\n    smp3.rgb *= smp3.a;\n    sum += smp3 * 2.0;\n    vec4 smp4 = texture2D(inTexture, uv + offset5);\n    smp4.rgb *= smp4.a;\n    sum += smp4;\n    vec4 smp5 = texture2D(inTexture, uv + offset6);\n    smp5.rgb *= smp5.a;\n    sum += smp5 * 2.0;\n    vec4 smp6 = texture2D(inTexture, uv + offset7);\n    smp6.rgb *= smp6.a;\n    sum += smp6;\n    vec4 smp7 = texture2D(inTexture, uv + offset8);\n    smp7.rgb *= smp7.a;\n    sum += smp7 * 2.0;\n\n    vec4 result = sum / 12.0;\n    float checkAlpha = texture2D(textureToCheck, gl_TexCoord[0].st).a;\n    gl_FragColor = vec4(result.rgb / result.a, mix(result.a, result.a * (1.0 - checkAlpha), float(check)));\n}\n"
   ),
   KAWASE_DOWN(
      "#version 120\n\nuniform sampler2D inTexture;\nuniform vec2 offset, halfpixel, iResolution;\n\nvoid main() {\n    vec2 uv = gl_FragCoord.xy / iResolution;\n    vec4 sum = texture2D(inTexture, uv) * 4.0;\n    sum += texture2D(inTexture, uv - halfpixel.xy * offset);\n    sum += texture2D(inTexture, uv + halfpixel.xy * offset);\n    sum += texture2D(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset);\n    sum += texture2D(inTexture, uv - vec2(halfpixel.x, -halfpixel.y) * offset);\n    gl_FragColor = vec4(sum.rgb * 0.125, 1.0);\n}"
   ),
   VERTEX("#version 120\n\nvoid main() {\n    gl_TexCoord[0] = gl_MultiTexCoord0;\n    gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;\n}"),
   KAWASE_UP(
      "#version 120\n\nuniform sampler2D inTexture, textureToCheck;\nuniform vec2 halfpixel, offset, iResolution;\nuniform int check;\n\nvoid main() {\n    vec2 uv = gl_FragCoord.xy / iResolution;\n    vec4 sum = texture2D(inTexture, uv + vec2(-halfpixel.x * 2.0, 0.0) * offset);\n    sum += texture2D(inTexture, uv + vec2(-halfpixel.x, halfpixel.y) * offset) * 2.0;\n    sum += texture2D(inTexture, uv + vec2(0.0, halfpixel.y * 2.0) * offset);\n    sum += texture2D(inTexture, uv + vec2(halfpixel.x, halfpixel.y) * offset) * 2.0;\n    sum += texture2D(inTexture, uv + vec2(halfpixel.x * 2.0, 0.0) * offset);\n    sum += texture2D(inTexture, uv + vec2(halfpixel.x, -halfpixel.y) * offset) * 2.0;\n    sum += texture2D(inTexture, uv + vec2(0.0, -halfpixel.y * 2.0) * offset);\n    sum += texture2D(inTexture, uv + vec2(-halfpixel.x, -halfpixel.y) * offset) * 2.0;\n    vec4 average = sum / 12.0;\n    gl_FragColor = vec4(average.rgb, mix(1.0, texture2D(textureToCheck, gl_TexCoord[0].st).a, check));\n}"
   ),
   GAUSSIAN_BLUR(
      "#version 120\n\nuniform sampler2D u_diffuse_sampler;\nuniform sampler2D u_other_sampler;\nuniform vec2 u_texel_size;\nuniform vec2 u_direction;\nuniform float u_radius;\nuniform float u_kernel[128];\n\nvoid main()\n{\n    vec2 uv = gl_TexCoord[0].st;\n\n    float alpha = texture2D(u_other_sampler, uv).a;\n    if (u_direction.x == 0.0 && alpha == 0.0) {\n        discard;\n    }\n\n    float half_radius = u_radius / 2.0;\n    vec4 pixel_color = texture2D(u_diffuse_sampler, uv) * u_kernel[0];\n\n    for (float f = 1; f <= u_radius; f++) {\n        vec2 offset = f * u_texel_size * u_direction;\n        pixel_color += texture2D(u_diffuse_sampler, uv - offset) * u_kernel[int(f)];\n        pixel_color += texture2D(u_diffuse_sampler, uv + offset) * u_kernel[int(f)];\n    }\n\n    gl_FragColor = vec4(pixel_color.rgb, u_direction.x == 0.0 ? alpha : 1.0);\n}"
   );

   public String shaderSource;
   public static GlslShader[] values = new GlslShader[]{
      VERTEX, GlslShader.GAUSSIAN_BLUR, GAUSSIAN_BLOOM, KAWASE_UP, KAWASE_DOWN, KAWASE_BLOOM_UP, KAWASE_BLOOM_DOWN, ELLIPSE
   };

   public static GlslShader fromName(String var0) {
      return Enum.valueOf(GlslShader.class, var0);
   }

    GlslShader(String var3) {
      this.shaderSource = var3;
   }

   public static GlslShader[] getValues() {
      return (GlslShader[])values.clone();
   }
}
