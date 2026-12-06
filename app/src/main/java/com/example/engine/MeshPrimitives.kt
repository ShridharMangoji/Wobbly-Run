package com.example.engine

import android.opengl.GLES20
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.nio.ShortBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class GlMesh(
    vertices: FloatArray,
    normals: FloatArray,
    indices: ShortArray
) {
    private val vertexBuffer: FloatBuffer = ByteBuffer.allocateDirect(vertices.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(vertices)
            position(0)
        }

    private val normalBuffer: FloatBuffer = ByteBuffer.allocateDirect(normals.size * 4)
        .order(ByteOrder.nativeOrder())
        .asFloatBuffer()
        .apply {
            put(normals)
            position(0)
        }

    private val indexBuffer: ShortBuffer = ByteBuffer.allocateDirect(indices.size * 2)
        .order(ByteOrder.nativeOrder())
        .asShortBuffer()
        .apply {
            put(indices)
            position(0)
        }

    val indexCount: Int = indices.size

    fun draw(posHandle: Int, normHandle: Int) {
        GLES20.glEnableVertexAttribArray(posHandle)
        GLES20.glVertexAttribPointer(posHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer)

        GLES20.glEnableVertexAttribArray(normHandle)
        GLES20.glVertexAttribPointer(normHandle, 3, GLES20.GL_FLOAT, false, 0, normalBuffer)

        GLES20.glDrawElements(GLES20.GL_TRIANGLES, indexCount, GLES20.GL_UNSIGNED_SHORT, indexBuffer)
    }
}

object MeshFactory {

    fun createBox(): GlMesh {
        val h = 0.5f
        val v = floatArrayOf(
            // Front (+Z)
            -h, -h,  h,   h, -h,  h,   h,  h,  h,  -h,  h,  h,
            // Back (-Z)
             h, -h, -h,  -h, -h, -h,  -h,  h, -h,   h,  h, -h,
            // Left (-X)
            -h, -h, -h,  -h, -h,  h,  -h,  h,  h,  -h,  h, -h,
            // Right (+X)
             h, -h,  h,   h, -h, -h,   h,  h, -h,   h,  h,  h,
            // Top (+Y)
            -h,  h,  h,   h,  h,  h,   h,  h, -h,  -h,  h, -h,
            // Bottom (-Y)
            -h, -h, -h,   h, -h, -h,   h, -h,  h,  -h, -h,  h
        )
        val n = floatArrayOf(
            0f, 0f, 1f,  0f, 0f, 1f,  0f, 0f, 1f,  0f, 0f, 1f,
            0f, 0f,-1f,  0f, 0f,-1f,  0f, 0f,-1f,  0f, 0f,-1f,
           -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f, -1f, 0f, 0f,
            1f, 0f, 0f,  1f, 0f, 0f,  1f, 0f, 0f,  1f, 0f, 0f,
            0f, 1f, 0f,  0f, 1f, 0f,  0f, 1f, 0f,  0f, 1f, 0f,
            0f,-1f, 0f,  0f,-1f, 0f,  0f,-1f, 0f,  0f,-1f, 0f
        )
        val idx = ShortArray(36)
        for (face in 0 until 6) {
            val base = (face * 4).toShort()
            val o = face * 6
            idx[o] = base
            idx[o + 1] = (base + 1).toShort()
            idx[o + 2] = (base + 2).toShort()
            idx[o + 3] = base
            idx[o + 4] = (base + 2).toShort()
            idx[o + 5] = (base + 3).toShort()
        }
        return GlMesh(v, n, idx)
    }

    fun createSphere(stacks: Int = 12, slices: Int = 16): GlMesh {
        val verts = ArrayList<Float>()
        val norms = ArrayList<Float>()
        val indices = ArrayList<Short>()

        for (i in 0..stacks) {
            val phi = PI * i / stacks
            val y = cos(phi).toFloat()
            val r = sin(phi).toFloat()
            for (j in 0..slices) {
                val theta = 2.0 * PI * j / slices
                val x = (r * cos(theta)).toFloat()
                val z = (r * sin(theta)).toFloat()
                verts.add(x * 0.5f)
                verts.add(y * 0.5f)
                verts.add(z * 0.5f)
                norms.add(x)
                norms.add(y)
                norms.add(z)
            }
        }

        val stride = slices + 1
        for (i in 0 until stacks) {
            for (j in 0 until slices) {
                val a = (i * stride + j).toShort()
                val b = ((i + 1) * stride + j).toShort()
                val c = ((i + 1) * stride + j + 1).toShort()
                val d = (i * stride + j + 1).toShort()
                indices.add(a); indices.add(b); indices.add(c)
                indices.add(a); indices.add(c); indices.add(d)
            }
        }
        return GlMesh(verts.toFloatArray(), norms.toFloatArray(), indices.toShortArray())
    }

    fun createCylinder(slices: Int = 16): GlMesh {
        val verts = ArrayList<Float>()
        val norms = ArrayList<Float>()
        val indices = ArrayList<Short>()

        // Side vertices
        for (i in 0..slices) {
            val angle = 2.0 * PI * i / slices
            val cx = cos(angle).toFloat()
            val cz = sin(angle).toFloat()
            // Top ring
            verts.add(cx * 0.5f); verts.add(0.5f); verts.add(cz * 0.5f)
            norms.add(cx); norms.add(0f); norms.add(cz)
            // Bottom ring
            verts.add(cx * 0.5f); verts.add(-0.5f); verts.add(cz * 0.5f)
            norms.add(cx); norms.add(0f); norms.add(cz)
        }
        for (i in 0 until slices) {
            val topA = (i * 2).toShort()
            val botA = (i * 2 + 1).toShort()
            val topB = ((i + 1) * 2).toShort()
            val botB = ((i + 1) * 2 + 1).toShort()
            indices.add(topA); indices.add(botA); indices.add(botB)
            indices.add(topA); indices.add(botB); indices.add(topB)
        }

        // Top cap
        val topCenterIdx = (verts.size / 3).toShort()
        verts.add(0f); verts.add(0.5f); verts.add(0f)
        norms.add(0f); norms.add(1f); norms.add(0f)
        val topRingStart = (verts.size / 3)
        for (i in 0..slices) {
            val angle = 2.0 * PI * i / slices
            verts.add((cos(angle) * 0.5).toFloat()); verts.add(0.5f); verts.add((sin(angle) * 0.5).toFloat())
            norms.add(0f); norms.add(1f); norms.add(0f)
        }
        for (i in 0 until slices) {
            indices.add(topCenterIdx)
            indices.add((topRingStart + i + 1).toShort())
            indices.add((topRingStart + i).toShort())
        }

        // Bottom cap
        val botCenterIdx = (verts.size / 3).toShort()
        verts.add(0f); verts.add(-0.5f); verts.add(0f)
        norms.add(0f); norms.add(-1f); norms.add(0f)
        val botRingStart = (verts.size / 3)
        for (i in 0..slices) {
            val angle = 2.0 * PI * i / slices
            verts.add((cos(angle) * 0.5).toFloat()); verts.add(-0.5f); verts.add((sin(angle) * 0.5).toFloat())
            norms.add(0f); norms.add(-1f); norms.add(0f)
        }
        for (i in 0 until slices) {
            indices.add(botCenterIdx)
            indices.add((botRingStart + i).toShort())
            indices.add((botRingStart + i + 1).toShort())
        }

        return GlMesh(verts.toFloatArray(), norms.toFloatArray(), indices.toShortArray())
    }

    fun createCone(slices: Int = 14): GlMesh {
        val verts = ArrayList<Float>()
        val norms = ArrayList<Float>()
        val indices = ArrayList<Short>()

        // Apex
        verts.add(0f); verts.add(0.5f); verts.add(0f)
        norms.add(0f); norms.add(1f); norms.add(0f)

        for (i in 0..slices) {
            val angle = 2.0 * PI * i / slices
            val cx = cos(angle).toFloat()
            val cz = sin(angle).toFloat()
            verts.add(cx * 0.5f); verts.add(-0.5f); verts.add(cz * 0.5f)
            norms.add(cx * 0.89f); norms.add(0.45f); norms.add(cz * 0.89f)
        }
        for (i in 0 until slices) {
            indices.add(0)
            indices.add((i + 2).toShort())
            indices.add((i + 1).toShort())
        }

        // Bottom cap
        val center = (verts.size / 3).toShort()
        verts.add(0f); verts.add(-0.5f); verts.add(0f)
        norms.add(0f); norms.add(-1f); norms.add(0f)
        val start = verts.size / 3
        for (i in 0..slices) {
            val angle = 2.0 * PI * i / slices
            verts.add((cos(angle) * 0.5).toFloat()); verts.add(-0.5f); verts.add((sin(angle) * 0.5).toFloat())
            norms.add(0f); norms.add(-1f); norms.add(0f)
        }
        for (i in 0 until slices) {
            indices.add(center)
            indices.add((start + i).toShort())
            indices.add((start + i + 1).toShort())
        }
        return GlMesh(verts.toFloatArray(), norms.toFloatArray(), indices.toShortArray())
    }

    fun createTorus(majorSegs: Int = 18, minorSegs: Int = 10, minorRadius: Float = 0.14f): GlMesh {
        val verts = ArrayList<Float>()
        val norms = ArrayList<Float>()
        val indices = ArrayList<Short>()
        val majorRadius = 0.5f

        for (i in 0..majorSegs) {
            val u = 2.0 * PI * i / majorSegs
            val cu = cos(u).toFloat()
            val su = sin(u).toFloat()
            for (j in 0..minorSegs) {
                val v = 2.0 * PI * j / minorSegs
                val cv = cos(v).toFloat()
                val sv = sin(v).toFloat()
                val r = majorRadius + minorRadius * cv
                verts.add(r * cu)
                verts.add(minorRadius * sv)
                verts.add(r * su)
                norms.add(cu * cv)
                norms.add(sv)
                norms.add(su * cv)
            }
        }

        val stride = minorSegs + 1
        for (i in 0 until majorSegs) {
            for (j in 0 until minorSegs) {
                val a = (i * stride + j).toShort()
                val b = ((i + 1) * stride + j).toShort()
                val c = ((i + 1) * stride + j + 1).toShort()
                val d = (i * stride + j + 1).toShort()
                indices.add(a); indices.add(b); indices.add(c)
                indices.add(a); indices.add(c); indices.add(d)
            }
        }
        return GlMesh(verts.toFloatArray(), norms.toFloatArray(), indices.toShortArray())
    }
}

object CartoonShader {
    const val VERTEX_SHADER = """
        uniform mat4 uMVPMatrix;
        uniform mat4 uModelMatrix;
        attribute vec3 aPosition;
        attribute vec3 aNormal;
        varying vec3 vNormal;
        varying vec3 vWorldPos;
        void main() {
            vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
            vWorldPos = worldPos.xyz;
            vNormal = normalize(mat3(uModelMatrix) * aNormal);
            gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
        }
    """

    const val FRAGMENT_SHADER = """
        precision mediump float;
        uniform vec4 uColor;
        uniform vec3 uLightDir;
        uniform vec3 uCameraPos;
        uniform vec3 uFogColor;
        uniform float uGloss;
        uniform float uEmissive;
        varying vec3 vNormal;
        varying vec3 vWorldPos;
        void main() {
            vec3 n = normalize(vNormal);
            vec3 l = normalize(uLightDir);
            vec3 v = normalize(uCameraPos - vWorldPos);

            float ndotl = max(dot(n, l), 0.0);
            float hemi = n.y * 0.22 + 0.78;
            float diffuse = 0.42 * hemi + 0.62 * ndotl;

            vec3 h = normalize(l + v);
            float spec = pow(max(dot(n, h), 0.0), 26.0) * uGloss;
            float rim = pow(1.0 - max(dot(n, v), 0.0), 3.0) * (0.35 * uGloss);

            vec3 lit = uColor.rgb * (diffuse + uEmissive) + vec3(1.0, 0.98, 0.94) * (spec + rim);

            float dist = length(uCameraPos - vWorldPos);
            float fogFactor = clamp((dist - 55.0) / 72.0, 0.0, 0.92);
            vec3 finalRgb = mix(lit, uFogColor, fogFactor);
            gl_FragColor = vec4(finalRgb, uColor.a);
        }
    """

    fun compileProgram(): Int {
        val vShader = compileShader(GLES20.GL_VERTEX_SHADER, VERTEX_SHADER)
        val fShader = compileShader(GLES20.GL_FRAGMENT_SHADER, FRAGMENT_SHADER)
        val program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vShader)
        GLES20.glAttachShader(program, fShader)
        GLES20.glLinkProgram(program)
        return program
    }

    private fun compileShader(type: Int, src: String): Int {
        val shader = GLES20.glCreateShader(type)
        GLES20.glShaderSource(shader, src)
        GLES20.glCompileShader(shader)
        return shader
    }
}
