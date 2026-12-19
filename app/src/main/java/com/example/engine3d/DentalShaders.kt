package com.example.engine3d

import android.opengl.GLES20

object DentalShaders {

    const val SURFACE_VERTEX_SHADER = """
        uniform mat4 uMVPMatrix;
        uniform mat4 uModelMatrix;
        uniform mat4 uNormalMatrix;

        attribute vec3 aPosition;
        attribute vec3 aNormal;

        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        varying vec3 vLocalPos;

        void main() {
            vLocalPos = aPosition;
            vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = worldPos.xyz;
            vWorldNormal = normalize((uNormalMatrix * vec4(aNormal, 0.0)).xyz);
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
        }
    """

    const val SURFACE_FRAGMENT_SHADER = """
        precision mediump float;

        uniform vec3 uCameraPos;
        uniform vec3 uBaseColor;
        uniform vec3 uEmissiveColor;
        uniform float uShininess;
        uniform float uSpecularStrength;
        uniform float uFresnelStrength;
        uniform float uAlpha;
        // 0 = standard/pathology/resin, 1 = tooth enamel, 2 = living gingiva/mucosa,
        // 3 = brushed surgical metal, 4 = tongue/lips/deep oral cavity, 5 = woven surgical gauze,
        // 6 = natural human facial skin
        uniform int uMaterialMode;
        uniform vec2 uToothBounds; // x = crown half-width, y = crown height
        uniform int uShaderQuality; // 0 = fast low-end, 1 = balanced medium, 2 = ultra high

        varying vec3 vWorldPos;
        varying vec3 vWorldNormal;
        varying vec3 vLocalPos;

        void main() {
            vec3 N = normalize(vWorldNormal);
            vec3 V = normalize(uCameraPos - vWorldPos);

            // Overhead scialytic dental operatory lamp
            vec3 lightPos1 = vec3(1.2, 6.8, 5.2);
            vec3 L1 = normalize(lightPos1 - vWorldPos);
            vec3 H1 = normalize(L1 + V);

            float ndl1 = dot(N, L1);
            float diff1 = max(ndl1, 0.0);
            float diff2 = 0.0;
            float diff3 = 0.0;
            vec3 H2 = H1;

            if (uShaderQuality >= 1) {
                vec3 lightPos2 = vec3(-4.8, 2.8, 3.6);
                vec3 L2 = normalize(lightPos2 - vWorldPos);
                H2 = normalize(L2 + V);
                diff2 = max(dot(N, L2), 0.0) * 0.38;
            }
            if (uShaderQuality >= 2) {
                vec3 lightPos3 = vec3(2.4, -2.0, 2.6);
                vec3 L3 = normalize(lightPos3 - vWorldPos);
                diff3 = max(dot(N, L3), 0.0) * 0.22;
            }

            // Hemispherical ambient occlusion / sky-bounce ratio
            float hemi = N.y * 0.5 + 0.5;
            vec3 hemiAmbient = mix(vec3(0.26, 0.21, 0.23), vec3(0.45, 0.47, 0.50), hemi);

            vec3 albedo = uBaseColor;
            float specMul = uSpecularStrength;
            float shininess = uShininess;
            float outAlpha = uAlpha;

            if (uMaterialMode == 1) {
                // Anatomical Tooth Enamel: cervical dentin glow -> body -> incisal translucency
                float halfW = max(uToothBounds.x, 0.12);
                float crownH = max(uToothBounds.y, 0.25);
                float hNorm = clamp(vLocalPos.y / crownH, 0.0, 1.0);
                float xNorm = clamp(abs(vLocalPos.x) / halfW, 0.0, 1.0);
                vec3 cejTint = uBaseColor * vec3(0.92, 0.80, 0.62);
                vec3 midEnamel = uBaseColor * vec3(1.02, 1.00, 0.96);
                vec3 incisalTrans = mix(uBaseColor, vec3(0.84, 0.91, 0.98), 0.34);

                albedo = mix(cejTint, midEnamel, smoothstep(0.04, 0.38, hNorm));
                albedo = mix(albedo, incisalTrans, smoothstep(0.75, 0.94, hNorm));

                if (uShaderQuality >= 2) {
                    vec3 incisalHalo = uBaseColor * vec3(1.03, 1.01, 0.97);
                    albedo = mix(albedo, incisalHalo, smoothstep(0.94, 1.0, hNorm) * 0.55);

                    float perikymata = sin(hNorm * 52.0 + sin(vLocalPos.x * 24.0) * 0.6) * 0.0045;
                    float labialLobe = cos(xNorm * 6.0) * 0.005 * smoothstep(0.25, 0.85, hNorm);
                    albedo = clamp(albedo + vec3(perikymata + labialLobe), 0.0, 1.0);

                    float radialNorm = length(vLocalPos.xz) / halfW;
                    float crossGroove = exp(-abs(vLocalPos.x / halfW) * 3.8) + exp(-abs(vLocalPos.z / halfW) * 3.8);
                    float occlusalZone = smoothstep(0.76, 0.96, hNorm);
                    float fissureMask = clamp(crossGroove * 0.36 + (1.0 - smoothstep(0.0, 0.72, radialNorm)) * 0.42, 0.0, 1.0);
                    float fissureDarken = occlusalZone * fissureMask * (1.0 - max(N.y, 0.0) * 0.65) * 0.22;
                    albedo = mix(albedo, albedo * vec3(0.84, 0.77, 0.65), fissureDarken);
                }

                // Crisp interproximal & cervical separation AO
                float interproxAO = smoothstep(0.54, 0.98, xNorm) * (1.0 - max(N.z, 0.0) * 0.55);
                float cervicalAO = (1.0 - smoothstep(0.0, 0.14, hNorm)) * 0.14;
                albedo *= (1.0 - interproxAO * 0.17 - cervicalAO);

                float wrap = max((ndl1 + 0.44) / 1.44, 0.0);
                diff1 = mix(diff1, wrap, 0.40);
            } else if (uMaterialMode == 2) {
                float wrap = max((ndl1 + 0.58) / 1.58, 0.0);
                diff1 = mix(diff1, wrap, 0.60);

                float crestBlend = smoothstep(-0.34, 0.08, vLocalPos.y);
                vec3 attachedGingiva = uBaseColor * vec3(1.04, 1.06, 1.05);
                vec3 vascularMucosa = uBaseColor * vec3(0.92, 0.76, 0.80);
                albedo = mix(vascularMucosa, attachedGingiva, crestBlend);

                if (uShaderQuality >= 2) {
                    float stipple = sin(vLocalPos.x * 46.0) * sin(vLocalPos.z * 46.0) * 0.022 * crestBlend;
                    albedo = clamp(albedo + vec3(stipple, stipple * 0.55, stipple * 0.65), 0.0, 1.0);
                }
                specMul *= 1.18;
            } else if (uMaterialMode == 3) {
                float brush = (uShaderQuality >= 1) ? sin(vLocalPos.y * 110.0) * 0.025 : 0.0;
                float envBand = smoothstep(-0.35, 0.85, N.y) * 0.34 + 0.10;
                albedo = clamp(mix(uBaseColor * 0.80, vec3(0.93, 0.97, 1.0), envBand) + vec3(brush), 0.0, 1.0);
            } else if (uMaterialMode == 4) {
                float wrap = max((ndl1 + 0.55) / 1.55, 0.0);
                diff1 = mix(diff1, wrap, 0.55);
                if (uShaderQuality >= 2) {
                    float papillae = sin(vLocalPos.x * 58.0 + vLocalPos.z * 14.0) * cos(vLocalPos.z * 54.0) * 0.032;
                    albedo = clamp(uBaseColor + vec3(papillae, papillae * 0.45, papillae * 0.55), 0.0, 1.0);
                }
                float depthShade = mix(0.28, 1.0, smoothstep(-3.4, -0.10, vWorldPos.z));
                albedo *= depthShade;
            } else if (uMaterialMode == 5) {
                if (uShaderQuality >= 1) {
                    float weave = (sin(vLocalPos.x * 80.0) * 0.5 + 0.5) * (sin(vLocalPos.z * 80.0) * 0.5 + 0.5);
                    albedo = uBaseColor * (0.89 + 0.13 * weave);
                }
                shininess = 8.0;
                specMul = 0.06;
            } else if (uMaterialMode == 6) {
                float wrap = max((ndl1 + 0.68) / 1.68, 0.0);
                diff1 = mix(diff1, wrap, 0.70);
                float radialDist = length(vLocalPos.xy * vec2(0.096, 0.112));
                if (uShaderQuality >= 1) {
                    float cheekBlush = smoothstep(0.35, 0.85, abs(vLocalPos.x) * 0.14) *
                        smoothstep(-0.2, 0.5, (vLocalPos.y + 1.5) * 0.15) * 0.07;
                    float noseWarmth = exp(-vLocalPos.x * vLocalPos.x * 0.55) *
                        smoothstep(4.2, 6.2, vLocalPos.y) * (1.0 - smoothstep(6.6, 8.2, vLocalPos.y)) * 0.06;
                    float microTone = (uShaderQuality >= 2) ? sin(vLocalPos.x * 22.0) * cos(vLocalPos.y * 22.0) * 0.008 : 0.0;
                    albedo = clamp(uBaseColor + vec3(cheekBlush + noseWarmth + microTone, microTone * 0.8, -(cheekBlush + noseWarmth) * 0.25), 0.0, 1.0);

                    float nxDist = abs(abs(vLocalPos.x) - 0.85);
                    float nyDist = abs(vLocalPos.y - 4.75);
                    float nostrilShade = exp(-nxDist * nxDist * 5.2) * exp(-nyDist * nyDist * 4.2) * 0.62;
                    albedo *= (1.0 - nostrilShade);
                }
                float vignette = mix(1.0, 0.44, smoothstep(0.64, 1.02, radialDist));
                albedo *= vignette;
                outAlpha = uAlpha * (1.0 - smoothstep(0.90, 1.04, radialDist));
            }

            float spec1 = pow(max(dot(N, H1), 0.0), shininess) * specMul;
            float specWet = (uShaderQuality >= 2 && uMaterialMode == 1)
                ? pow(max(dot(N, H1), 0.0), shininess * 2.6) * specMul * 0.72
                : 0.0;
            float spec2 = (uShaderQuality >= 1)
                ? pow(max(dot(N, H2), 0.0), max(8.0, shininess * 0.48)) * specMul * 0.36
                : 0.0;
            float spec2Wet = (uShaderQuality >= 2 && uMaterialMode == 1)
                ? pow(max(dot(N, H2), 0.0), shininess * 1.9) * specMul * 0.28
                : 0.0;
            float fresnel = (uShaderQuality >= 1)
                ? pow(1.0 - max(dot(N, V), 0.0), 2.7) * uFresnelStrength
                : 0.0;

            vec3 ambient = albedo * hemiAmbient;
            vec3 diffuse = albedo * (diff1 * 0.76 + diff2) + albedo * vec3(1.0, 0.85, 0.80) * diff3;
            vec3 specular = vec3(1.0, 0.99, 0.97) * (spec1 + specWet) + vec3(0.88, 0.96, 1.0) * (spec2 + spec2Wet);
            vec3 rimColor = (uMaterialMode == 2 || uMaterialMode == 4 || uMaterialMode == 6)
                ? vec3(1.0, 0.66, 0.70)
                : vec3(0.84, 0.96, 1.0);
            vec3 rim = rimColor * fresnel;

            vec3 finalColor = ambient + diffuse + specular + rim + uEmissiveColor;
            gl_FragColor = vec4(clamp(finalColor, 0.0, 1.0), outAlpha);
        }
    """

    const val PARTICLE_VERTEX_SHADER = """
        uniform mat4 uMVPMatrix;
        attribute vec3 aPosition;
        attribute float aSize;
        attribute vec4 aColor;

        varying vec4 vColor;

        void main() {
            vColor = aColor;
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
            gl_PointSize = aSize;
        }
    """

    const val PARTICLE_FRAGMENT_SHADER = """
        precision mediump float;
        varying vec4 vColor;

        void main() {
            vec2 coord = gl_PointCoord - vec2(0.5);
            float dist = length(coord);
            if (dist > 0.5) discard;
            float softAlpha = smoothstep(0.5, 0.06, dist) * vColor.a;
            gl_FragColor = vec4(vColor.rgb, softAlpha);
        }
    """

    fun compileProgram(vertexSource: String, fragmentSource: String): Int {
        val vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexSource)
        val fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vertexShader)
        GLES20.glAttachShader(program, fragmentShader)
        GLES20.glLinkProgram(program)
        GLES20.glDeleteShader(vertexShader)
        GLES20.glDeleteShader(fragmentShader)
        return program
    }

    private fun loadShader(type: Int, shaderCode: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, shaderCode)
        GLES20.glCompileShader(shader)
        return shader
    }
}
