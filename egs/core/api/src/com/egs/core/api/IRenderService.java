/*
 * Eclipse Game Suite (EGS) - Rendering Service Interface
 * 
 * Defines the contract for rendering operations in EGS.
 * This interface provides comprehensive control over graphics rendering,
 * materials, shaders, and visual effects.
 */
package com.egs.core.api;

import java.util.List;

/**
 * Service interface for rendering operations in the Eclipse Game Suite.
 * 
 * <p>The IRenderService provides the primary interface for all graphical output
 * operations. It abstracts the underlying graphics API (OpenGL, Vulkan, etc.)
 * and provides high-level primitives for scene composition, material application,
 * and visual effects.</p>
 * 
 * <p>Rendering Pipeline:</p>
 * <ul>
 *   <li>Shadow map generation</li>
 *   <li>Depth pre-pass</li>
 *   <li>Main opaque rendering</li>
 *   <li>Transparent object rendering</li>
 *   <li>Post-processing effects</li>
 *   <li>UI overlay composition</li>
 * </ul>
 * 
 * <p>Supported Features:</p>
 * <ul>
 *   <li>PBR rendering with metallic-roughness workflow</li>
 *   <li>Physically-based lighting (IBL, punctual lights)</li>
 *   <li>Dynamic shadow mapping (PCF, VSM)</li>
 *   <li>Screen-space effects (SSAO, SSR, bloom)</li>
 *   <li>Level-of-detail (LOD) management</li>
 *   <li>Instanced rendering for particle systems</li>
 * </ul>
 * 
 * <p>Service Properties:</p>
 * <ul>
 *   <li>OSGi Service Property: com.egs.service.type=render-service</li>
 *   <li>Cardinality: singleton-per-engine</li>
 *   <li>Activation: On engine initialization</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IRenderService {
    
    /**
     * Returns the graphics API being used.
     * 
     * @return The {@link GraphicsAPI} enumeration value
     */
    EngineConfiguration.GraphicsAPI getGraphicsAPI();
    
    /**
     * Returns the major version of the graphics API.
     * 
     * @return Major version number
     */
    int getAPIMajorVersion();
    
    /**
     * Returns the minor version of the graphics API.
     * 
     * @return Minor version number
     */
    int getAPIMinorVersion();
    
    /**
     * Returns renderer information.
     * 
     * @return Human-readable renderer string
     */
    String getRendererInfo();
    
    /**
     * Returns vendor information.
     * 
     * @return Human-readable vendor string
     */
    String getVendorInfo();
    
    /**
     * Checks if a specific feature is supported.
     * 
     * @param feature The feature to check
     * @return true if supported
     */
    boolean isFeatureSupported(RenderFeature feature);
    
    /**
     * Returns the maximum texture size supported.
     * 
     * @return Maximum texture dimension
     */
    int getMaxTextureSize();
    
    /**
     * Returns the maximum number of texture units.
     * 
     * @return Maximum texture unit count
     */
    int getMaxTextureUnits();
    
    /**
     * Returns the maximum number of uniform buffer bindings.
     * 
     * @return Maximum UBO binding count
     */
    int getMaxUniformBufferBindings();
    
    /**
     * Creates a new render target.
     * 
     * @param config The render target configuration
     * @return The created render target
     */
    RenderTarget createRenderTarget(RenderTargetConfig config);
    
    /**
     * Destroys a render target.
     * 
     * @param target The target to destroy
     */
    void destroyRenderTarget(RenderTarget target);
    
    /**
     * Creates a new shader program.
     * 
     * @param config The shader program configuration
     * @return The created shader program
     */
    ShaderProgram createShaderProgram(ShaderProgramConfig config);
    
    /**
     * Destroys a shader program.
     * 
     * @param program The program to destroy
     */
    void destroyShaderProgram(ShaderProgram program);
    
    /**
     * Creates a new material.
     * 
     * @param shader The shader to use
     * @return The created material
     */
    Material createMaterial(ShaderProgram shader);
    
    /**
     * Creates a new mesh.
     * 
     * @param config The mesh configuration
     * @return The created mesh
     */
    Mesh createMesh(MeshConfig config);
    
    /**
     * Destroys a mesh.
     * 
     * @param mesh The mesh to destroy
     */
    void destroyMesh(Mesh mesh);
    
    /**
     * Creates a new texture.
     * 
     * @param config The texture configuration
     * @return The created texture
     */
    Texture createTexture(TextureConfig config);
    
    /**
     * Updates texture data.
     * 
     * @param texture The texture to update
     * @param data The new pixel data
     * @param mipLevel Mipmap level to update
     */
    void updateTexture(Texture texture, TextureData data, int mipLevel);
    
    /**
     * Destroys a texture.
     * 
     * @param texture The texture to destroy
     */
    void destroyTexture(Texture texture);
    
    /**
     * Creates a new frame buffer.
     * 
     * @param config The framebuffer configuration
     * @return The created framebuffer
     */
    Framebuffer createFramebuffer(FramebufferConfig config);
    
    /**
     * Destroys a framebuffer.
     * 
     * @param framebuffer The framebuffer to destroy
     */
    void destroyFramebuffer(Framebuffer framebuffer);
    
    /**
     * Sets the active render target.
     * 
     * @param target The target to bind, or null for screen
     */
    void setRenderTarget(RenderTarget target);
    
    /**
     * Clears the current render target.
     * 
     * @param buffers Buffers to clear (color, depth, stencil)
     * @param color Clear color
     * @param depth Clear depth value
     * @param stencil Clear stencil value
     */
    void clear(RenderBufferMask buffers, Color color, float depth, int stencil);
    
    /**
     * Draws a mesh with the specified material.
     * 
     * @param mesh The mesh to draw
     * @param material The material to use
     * @param instanceCount Number of instances (1 for normal rendering)
     */
    void drawMesh(Mesh mesh, Material material, int instanceCount);
    
    /**
     * Draws a portion of a mesh.
     * 
     * @param mesh The mesh to draw
     * @param material The material to use
     * @param startVertex First vertex to draw
     * @param vertexCount Number of vertices to draw
     * @param instanceCount Number of instances
     */
    void drawMeshRange(Mesh mesh, Material material, int startVertex, int vertexCount, int instanceCount);
    
    /**
     * Draws using an index buffer.
     * 
     * @param mesh The mesh to draw
     * @param material The material to use
     * @param indexType Type of indices (ushort, uint)
     * @param indexOffset Offset into index buffer
     * @param indexCount Number of indices to draw
     * @param instanceCount Number of instances
     */
    void drawIndexedMesh(Mesh mesh, Material material, IndexType indexType, 
                         long indexOffset, int indexCount, int instanceCount);
    
    /**
     * Sets the viewport dimensions.
     * 
     * @param x Viewport X origin
     * @param y Viewport Y origin
     * @param width Viewport width
     * @param height Viewport height
     */
    void setViewport(int x, int y, int width, int height);
    
    /**
     * Enables or disables culling.
     * 
     * @param face The face to cull (front, back, none)
     */
    void setFaceCulling(FaceCullingMode face);
    
    /**
     * Sets the blend mode.
     * 
     * @param mode The blend mode
     */
    void setBlendMode(BlendMode mode);
    
    /**
     * Sets the depth write mode.
     * 
     * @param write true to write to depth buffer
     */
    void setDepthWrite(boolean write);
    
    /**
     * Sets the depth test mode.
     * 
     * @param test The depth comparison function
     */
    void setDepthTest(DepthTestMode test);
    
    /**
     * Sets the polygon fill mode.
     * 
     * @param mode Fill mode (fill, line, point)
     */
    void setPolygonMode(PolygonMode mode);
    
    /**
     * Uploads uniform data to the currently bound shader.
     * 
     * @param name Uniform name
     * @param value Uniform value
     */
    void setUniform(String name, UniformValue value);
    
    /**
     * Binds a texture to a texture unit.
     * 
     * @param unit Texture unit index
     * @param texture The texture to bind
     * @param sampler The sampler to use (optional)
     */
    void bindTexture(int unit, Texture texture, TextureSampler sampler);
    
    /**
     * Begins a render pass.
     * 
     * @param pass The render pass configuration
     */
    void beginRenderPass(RenderPass pass);
    
    /**
     * Ends the current render pass.
     */
    void endRenderPass();
    
    /**
     * Begins a compute dispatch.
     * 
     * @param program The compute shader program
     * @param groupsX Workgroup count in X
     * @param groupsY Workgroup count in Y
     * @param groupsZ Workgroup count in Z
     */
    void dispatchCompute(ShaderProgram program, int groupsX, int groupsY, int groupsZ);
    
    /**
     * Presents the rendered frame.
     */
    void present();
    
    /**
     * Takes a screenshot of the current frame.
     * 
     * @return Screenshot as texture data
     */
    TextureData takeScreenshot();
    
    /**
     * Returns performance statistics for the last frame.
     * 
     * @return Render statistics
     */
    RenderStatistics getStatistics();
    
    /**
     * Enumeration of render features that may be queried.
     */
    enum RenderFeature {
        TEXTURE_COMPRESSION_BC,
        TEXTURE_COMPRESSION_ETC2,
        TEXTURE_COMPRESSION_ASTC,
        MULTISAMPLE_ANTIALIASING,
        HARDWARE_INSTANCING,
        VERTEX_ARRAY_OBJECTS,
        TEXTURE_SAMPLERS,
        FLOAT_TEXTURES,
        TEXTURE_VIEW,
        BUFFER_STORAGE,
        COMPUTE_SHADERS,
        GEOMETRY_SHADERS,
        TESSELLATION_SHADERS,
        DEPTH_CLAMP,
        DEPTH_BOUNDS,
        SAMPLE_SHADING,
        USER_CLIP_PLANES,
        CONSERVATIVE_RASTERIZATION,
        RASTERIZER_DISCARD,
        MULTI_DRAW_INDIRECT,
        PATCH_VERTICES,
        FRAMEBUFFER_OBJECT,
        DEPTH_TEXTURE,
        STENCIL_TEXTURE
    }
    
    /**
     * Buffer mask for clearing operations.
     */
    enum RenderBufferMask {
        COLOR,
        DEPTH,
        STENCIL,
        COLOR_DEPTH,
        ALL
    }
    
    /**
     * Face culling modes.
     */
    enum FaceCullingMode {
        NONE,
        FRONT,
        BACK,
        FRONT_AND_BACK
    }
    
    /**
     * Blend modes.
     */
    enum BlendMode {
        NONE,
        ALPHA,
        ADDITIVE,
        MULTIPLY,
        SCREEN,
        SUBTRACT,
        MIN,
        MAX
    }
    
    /**
     * Depth test comparison modes.
     */
    enum DepthTestMode {
        NONE,
        NEVER,
        LESS,
        EQUAL,
        LESS_EQUAL,
        GREATER,
        NOT_EQUAL,
        GREATER_EQUAL,
        ALWAYS
    }
    
    /**
     * Polygon fill modes.
     */
    enum PolygonMode {
        FILL,
        LINE,
        POINT
    }
    
    /**
     * Index buffer types.
     */
    enum IndexType {
        USHORT,
        UINT
    }
    
    /**
     * Render target configuration.
     */
    interface RenderTargetConfig {
        int getWidth();
        int getHeight();
        int getSamples();
        boolean hasDepthAttachment();
        boolean hasStencilAttachment();
    }
    
    /**
     * A render target (framebuffer with attachments).
     */
    interface RenderTarget {
        int getWidth();
        int getHeight();
        int getSamples();
        Texture getColorAttachment(int index);
        Texture getDepthAttachment();
        Texture getStencilAttachment();
        void resize(int width, int height);
    }
    
    /**
     * Shader program configuration.
     */
    interface ShaderProgramConfig {
        String getVertexShader();
        String getFragmentShader();
        String getGeometryShader();
        String getTessellationControlShader();
        String getTessellationEvaluationShader();
        String getComputeShader();
        List<ShaderUniform> getUniforms();
    }
    
    /**
     * Shader uniform definition.
     */
    interface ShaderUniform {
        String getName();
        UniformType getType();
        int getLocation();
        int getBinding();
    }
    
    /**
     * Uniform data types.
     */
    enum UniformType {
        FLOAT, VEC2, VEC3, VEC4,
        INT, IVEC2, IVEC3, IVEC4,
        UINT, UVEC2, UVEC3, UVEC4,
        BOOL, BVEC2, BVEC3, BVEC4,
        MAT2, MAT3, MAT4, MAT2X3, MAT3X2, MAT2X4, MAT4X2, MAT3X4, MAT4X3,
        SAMPLER_2D, SAMPLER_3D, SAMPLER_CUBE, SAMPLER_2D_ARRAY,
        SAMPLER_BUFFER, SAMPLER_2D_MS
    }
    
    /**
     * Uniform value container.
     */
    interface UniformValue {
        UniformType getType();
        Object getValue();
    }
    
    /**
     * Material configuration.
     */
    interface Material {
        ShaderProgram getShader();
        MaterialParameter getParameter(String name);
        void setParameter(String name, UniformValue value);
        void setTexture(String name, Texture texture);
        void setSampler(String name, TextureSampler sampler);
        RenderState getRenderState();
        void setRenderState(RenderState state);
        Material copy();
    }
    
    /**
     * Material parameter.
     */
    interface MaterialParameter {
        String getName();
        UniformType getType();
        UniformValue getValue();
        void setValue(UniformValue value);
        boolean isTexture();
        Texture getTexture();
        void setTexture(Texture texture);
    }
    
    /**
     * Render state configuration.
     */
    interface RenderState {
        FaceCullingMode getCulling();
        BlendMode getBlendMode();
        boolean isDepthWrite();
        DepthTestMode getDepthTest();
        PolygonMode getPolygonMode();
        float getLineWidth();
    }
    
    /**
     * Mesh configuration.
     */
    interface MeshConfig {
        float[] getVertices();
        int[] getIndices();
        MeshAttribute[] getAttributes();
        MeshPrimitive getPrimitiveType();
        boolean isStatic();
    }
    
    /**
     * Mesh attribute definition.
     */
    interface MeshAttribute {
        String getName();
        int getComponentCount();
        boolean isNormalized();
        int getOffset();
        int getStride();
    }
    
    /**
     * Mesh primitive types.
     */
    enum MeshPrimitive {
        POINTS, LINES, LINE_STRIP, TRIANGLES, TRIANGLE_STRIP, TRIANGLE_FAN,
        LINES_ADJACENCY, LINE_STRIP_ADJACENCY, TRIANGLES_ADJACENCY, 
        TRIANGLE_STRIP_ADJACENCY, PATCHES
    }
    
    /**
     * A GPU mesh.
     */
    interface Mesh {
        int getVertexCount();
        int getIndexCount();
        MeshPrimitive getPrimitiveType();
        IndexType getIndexType();
        AABB getBoundingBox();
        void setBoundingBox(AABB box);
        void dispose();
    }
    
    * Axis-aligned bounding box.
     */
    interface AABB {
        float getMinX();
        float getMinY();
        float getMinZ();
        float getMaxX();
        float getMaxY();
        float getMaxZ();
        boolean contains(float x, float y, float z);
        boolean intersects(AABB other);
        AABB merge(AABB other);
        AABB intersect(AABB other);
    }
    
    /**
     * Texture configuration.
     */
    interface TextureConfig {
        int getWidth();
        int getHeight();
        int getDepth();
        TextureFormat getFormat();
        TextureType getType();
        int getLevels();
        int getSamples();
        byte[] getData();
        TextureData getTextureData();
        boolean isGenerateMipmaps();
        boolean isSRGB();
    }
    
    /**
     * Texture data container.
     */
    interface TextureData {
        int getWidth();
        int getHeight();
        int getDepth();
        TextureFormat getFormat();
        byte[] getPixels();
        int getPitch();
    }
    
    /**
     * Texture formats.
     */
    enum TextureFormat {
        R8, R8_SNORM, R16, R16_SNORM, RG8, RG8_SNORM, RG16, RG16_SNORM,
        R3_G3_B2, RGB4, RGB5, RGB8, RGB8_SNORM, RGB10, RGB10_A2, RGB12, RGB16,
        RGBA2, RGBA4, RGB5_A1, RGBA8, RGBA8_SNORM, RGB10_A2UI, RGBA12, RGBA16,
        SRGB8, SRGB8_ALPHA8, R16F, RG16F, RGB16F, RGBA16F,
        R32F, RG32F, RGB32F, RGBA32F,
        R11F_G11F_B10F, RGB9_E5,
        R8I, R8UI, R16I, R16UI, R32I, R32UI,
        RG8I, RG8UI, RG16I, RG16UI, RG32I, RG32UI,
        RGB8I, RGB8UI, RGB16I, RGB16UI, RGB32I, RGB32UI,
        RGBA8I, RGBA8UI, RGBA16I, RGBA16UI, RGBA32I, RGBA32UI,
        DEPTH_COMPONENT16, DEPTH_COMPONENT24, DEPTH_COMPONENT32,
        DEPTH24_STENCIL8, DEPTH32_STENCIL8,
        STENCIL_INDEX8,
        COMPRESSED_RG, COMPRESSED_RGB, COMPRESSED_RGBA,
        COMPRESSED_SRGB, COMPRESSED_SRGB_ALPHA
    }
    
    /**
     * Texture types.
     */
    enum TextureType {
        TEXTURE_1D, TEXTURE_2D, TEXTURE_3D, TEXTURE_CUBE, TEXTURE_1D_ARRAY,
        TEXTURE_2D_ARRAY, TEXTURE_CUBE_ARRAY
    }
    
    /**
     * A GPU texture.
     */
    interface Texture {
        int getWidth();
        int getHeight();
        int getDepth();
        int getLevels();
        TextureFormat getFormat();
        TextureType getType();
        TextureSampler getSampler();
        void setSampler(TextureSampler sampler);
        void dispose();
    }
    
    /**
     * Texture sampler configuration.
     */
    interface TextureSampler {
        TextureFilter getMinFilter();
        TextureFilter getMagFilter();
        TextureFilter getMipFilter();
        TextureWrap getWrapU();
        TextureWrap getWrapV();
        TextureWrap getWrapW();
        float getLodBias();
        float getMinLod();
        float getMaxLod();
        float getAnisotropy();
        Color getBorderColor();
    }
    
    /**
     * Texture filtering modes.
     */
    enum TextureFilter {
        NEAREST, LINEAR,
        NEAREST_MIPMAP_NEAREST, NEAREST_MIPMAP_LINEAR,
        LINEAR_MIPMAP_NEAREST, LINEAR_MIPMAP_LINEAR
    }
    
    /**
     * Texture wrapping modes.
     */
    enum TextureWrap {
        REPEAT, MIRRORED_REPEAT, CLAMP_TO_EDGE, CLAMP_TO_BORDER, MIRROR_CLAMP_TO_EDGE
    }
    
    /**
     * Framebuffer configuration.
     */
    interface FramebufferConfig {
        RenderTarget getColorTarget();
        RenderTarget getDepthTarget();
        RenderTarget getStencilTarget();
        FramebufferDrawBuffers[] getDrawBuffers();
        FramebufferReadBuffer getReadBuffer();
    }
    
    /**
     * Draw buffer attachments.
     */
    enum FramebufferDrawBuffers {
        NONE, ALL, COLOR_ATTACHMENT0, COLOR_ATTACHMENT1, COLOR_ATTACHMENT2,
        COLOR_ATTACHMENT3, COLOR_ATTACHMENT4, COLOR_ATTACHMENT5, COLOR_ATTACHMENT6,
        COLOR_ATTACHMENT7, COLOR_ATTACHMENT8, COLOR_ATTACHMENT9, COLOR_ATTACHMENT10,
        COLOR_ATTACHMENT11, COLOR_ATTACHMENT12, COLOR_ATTACHMENT13, COLOR_ATTACHMENT14,
        COLOR_ATTACHMENT15
    }
    
    /**
     * Read buffer attachment.
     */
    enum FramebufferReadBuffer {
        NONE, COLOR_ATTACHMENT0, COLOR_ATTACHMENT1, COLOR_ATTACHMENT2,
        COLOR_ATTACHMENT3, COLOR_ATTACHMENT4, COLOR_ATTACHMENT5, COLOR_ATTACHMENT6,
        COLOR_ATTACHMENT7, COLOR_ATTACHMENT8, COLOR_ATTACHMENT9, COLOR_ATTACHMENT10,
        COLOR_ATTACHMENT11, COLOR_ATTACHMENT12, COLOR_ATTACHMENT13, COLOR_ATTACHMENT14,
        COLOR_ATTACHMENT15
    }
    
    /**
     * A framebuffer object.
     */
    interface Framebuffer {
        int getWidth();
        int getHeight();
        void bind();
        void unbind();
        void checkStatus();
        boolean isComplete();
        void dispose();
    }
    
    /**
     * Render pass configuration.
     */
    interface RenderPass {
        Framebuffer getFramebuffer();
        RenderBufferMask getClearMask();
        Color getClearColor();
        float getClearDepth();
        int getClearStencil();
        RenderPassAttachment[] getAttachments();
        int getSubpass();
    }
    
    /**
     * Render pass attachment.
     */
    interface RenderPassAttachment {
        Texture getTexture();
        int getMipLevel();
        int getLayer();
    }
    
    /**
     * RGBA color container.
     */
    interface Color {
        float getR();
        float getG();
        float getB();
        float getA();
        static Color rgb(float r, float g, float b) { return null; }
        static Color rgba(float r, float g, float b, float a) { return null; }
        static Color hex(int hex) { return null; }
        static Color fromHSV(float h, float s, float v) { return null; }
        Color withAlpha(float a);
        Color multiply(Color other);
        Color add(Color other);
    }
    
    /**
     * Shader program.
     */
    interface ShaderProgram {
        int getProgramId();
        int getUniformLocation(String name);
        void setUniform(String name, UniformValue value);
        void setUniformBlock(String name, int binding);
        void bind();
        void unbind();
        void dispose();
        String getSource(ShaderType type);
        ShaderType getType();
    }
    
    /**
     * Shader types.
     */
    enum ShaderType {
        VERTEX, FRAGMENT, GEOMETRY, TESSELLATION_CONTROL, 
        TESSELLATION_EVALUATION, COMPUTE
    }
    
    /**
     * Render statistics for the last frame.
     */
    interface RenderStatistics {
        long getFrameTimeNanos();
        int getDrawCalls();
        int getTriangleCount();
        int getVertexCount();
        int getTextureBindings();
        int getShaderSwitches();
        long getGPUTimeNanos();
        float getFPS();
        float getFrameTimeMs();
    }
}
