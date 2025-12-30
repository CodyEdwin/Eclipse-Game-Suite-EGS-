/*
 * Eclipse Game Suite (EGS) - Physics Service Interface
 * 
 * Defines the contract for physics simulation in EGS.
 * This interface provides comprehensive control over rigid body dynamics,
 * collision detection, and constraint solving.
 */
package com.egs.core.api;

import java.util.List;

/**
 * Service interface for physics simulation in the Eclipse Game Suite.
 * 
 * <p>The IPhysicsService provides the primary interface for all physics-related
 * operations including rigid body dynamics, collision detection, ray casting,
 * and constraint solving. It integrates with the ECS system for efficient
 * component-based physics entities.</p>
 * 
 * <p>Supported Physics Features:</p>
 * <ul>
 *   <li>Rigid body dynamics (dynamic, kinematic, static)</li>
 *   <li>Collision detection (continuous and discrete)</li>
 *   <li>Collision response with friction and restitution</li>
 *   <li>Joint constraints (hinge, slider, ball-socket, fixed)</li>
 *   <li>Ray casting and collision queries</li>
 *   <li>Trigger volumes and sensor bodies</li>
 *   <li>Character controller support</li>
 *   <li>Vehicle dynamics</li>
 *   <li>Soft body simulation</li>
 *   <li>Cloth simulation</li>
 * </ul>
 * 
 * <p>Service Properties:</p>
 * <ul>
 *   <li>OSGi Service Property: com.egs.service.type=physics-service</li>
 *   <li>Cardinality: singleton-per-scene</li>
 *   <li>Activation: On scene load</li>
 * </ul>
 * 
 * @author Eclipse Game Suite Development Team
 * @version 3.0.0
 * @since 1.0.0
 */
public interface IPhysicsService {
    
    /**
     * Returns the physics engine being used.
     * 
     * @return The {@link PhysicsEngine} enumeration value
     */
    EngineConfiguration.PhysicsEngine getPhysicsEngine();
    
    /**
     * Sets the gravity vector.
     * 
     * @param x X component
     * @param y Y component
     * @param z Z component
     */
    void setGravity(float x, float y, float z);
    
    /**
     * Returns the current gravity vector.
     * 
     * @return Gravity vector as array [x, y, z]
     */
    float[] getGravity();
    
    /**
     * Sets the simulation accuracy/precision.
     * 
     * <p>Higher values provide more accurate results but require more CPU time.</p>
     * 
     * @param accuracy Accuracy value (1.0 = normal, higher = more accurate)
     */
    void setAccuracy(float accuracy);
    
    /**
     * Returns the current simulation accuracy.
     * 
     * @return Accuracy value
     */
    float getAccuracy();
    
    /**
     * Sets the maximum number of physics steps per frame.
     * 
     * @param steps Maximum steps
     */
    void setMaxSubSteps(int steps);
    
    /**
     * Gets the maximum number of physics steps per frame.
     * 
     * @return Maximum steps
     */
    int getMaxSubSteps();
    
    /**
     * Creates a new rigid body.
     * 
     * @param config The rigid body configuration
     * @return The created rigid body
     */
    RigidBody createRigidBody(RigidBodyConfig config);
    
    /**
     * Destroys a rigid body.
     * 
     * @param body The body to destroy
     */
    void destroyRigidBody(RigidBody body);
    
    /**
     * Creates a new collision shape.
     * 
     * @param config The shape configuration
     * @return The created shape
     */
    CollisionShape createCollisionShape(CollisionShapeConfig config);
    
    /**
     * Destroys a collision shape.
     * 
     * @param shape The shape to destroy
     */
    void destroyCollisionShape(CollisionShape shape);
    
    /**
     * Creates a new physics material.
     * 
     * @param friction Friction coefficient
     * @param restitution Restitution (bounciness)
     * @param rollingFriction Rolling friction coefficient
     * @return The created material
     */
    PhysicsMaterial createMaterial(float friction, float restitution, float rollingFriction);
    
    /**
     * Creates a new constraint between two bodies.
     * 
     * @param type The constraint type
     * @param bodyA First body
     * @param bodyB Second body
     * @param config Constraint configuration
     * @return The created constraint
     */
    PhysicsConstraint createConstraint(ConstraintType type, RigidBody bodyA, 
                                       RigidBody bodyB, ConstraintConfig config);
    
    /**
     * Destroys a constraint.
     * 
     * @param constraint The constraint to destroy
     */
    void destroyConstraint(PhysicsConstraint constraint);
    
    /**
     * Creates a new action for custom physics behavior.
     * 
     * @param action The custom action
     */
    void addAction(PhysicsAction action);
    
    /**
     * Removes a custom physics action.
     * 
     * @param action The action to remove
     */
    void removeAction(PhysicsAction action);
    
    /**
     * Performs a ray cast.
     * 
     * @param rayStart Ray start point
     * @param rayEnd Ray end point
     * @param collisionFilter Filter for what to hit
     * @return Ray cast result
     */
    RayCastResult rayCast(float[] rayStart, float[] rayEnd, CollisionFilter collisionFilter);
    
    /**
     * Performs a ray cast with multiple hits.
     * 
     * @param rayStart Ray start point
     * @param rayEnd Ray end point
     * @param collisionFilter Filter for what to hit
     * @param maxHits Maximum number of hits
     * @return List of hit results
     */
    List<RayCastResult> rayCastMultiple(float[] rayStart, float[] rayEnd, 
                                         CollisionFilter collisionFilter, int maxHits);
    
    /**
     * Performs a convex sweep test.
     * 
     * @param shape The shape to sweep
     * @param startTransform Start transform
     * @param endTransform End transform
     * @param collisionFilter Filter for what to hit
     * @return Sweep result
     */
    SweepResult convexSweep(CollisionShape shape, Transform startTransform,
                            Transform endTransform, CollisionFilter collisionFilter);
    
    /**
     * Finds all overlapping pairs within a region.
     * 
     * @param aabb The AABB to query
     * @param collisionFilter Filter for what to check
     * @return List of overlapping pairs
     */
    List<CollisionPair> getOverlappingPairs(AABB aabb, CollisionFilter collisionFilter);
    
    /**
     * Sets debug drawing enabled.
     * 
     * @param enabled true to enable debug drawing
     */
    void setDebugDrawingEnabled(boolean enabled);
    
    /**
     * Checks if debug drawing is enabled.
     * 
     * @return true if enabled
     */
    isDebugDrawingEnabled();
    
    /**
     * Gets the debug drawer for custom debug visualization.
     * 
     * @return Debug drawer
     */
    DebugDrawer getDebugDrawer();
    
    /**
     * Registers a collision listener.
     * 
     * @param listener The listener to register
     */
    void addCollisionListener(PhysicsCollisionListener listener);
    
    /**
     * Unregisters a collision listener.
     * 
     * @param listener The listener to remove
     */
    void removeCollisionListener(PhysicsCollisionListener listener);
    
    /**
     * Steps the physics simulation forward.
     * 
     * @param deltaTime Time to simulate in seconds
     */
    void stepSimulation(float deltaTime);
    
    /**
     * Steps the physics simulation with explicit timing.
     * 
     * @param deltaTime Time to simulate
     * @param maxSubSteps Maximum physics steps
     * @param fixedTimeStep Fixed timestep for interpolation
     */
    void stepSimulation(float deltaTime, int maxSubSteps, float fixedTimeStep);
    
    /**
     * Synchronizes physics bodies with their graphics representations.
     */
    void synchronizeTransforms();
    
    /**
     * Clears all physics state.
     */
    void clear();
    
    /**
     * Returns performance statistics.
     * 
     * @return Physics statistics
     */
    PhysicsStatistics getStatistics();
    
    /**
     * Physics engine enumeration.
     */
    enum PhysicsEngine {
        JBOX2D, BULLET, PHYSX, NONE
    }
    
    /**
     * Constraint types.
     */
    enum ConstraintType {
        HINGE,
        SLIDER,
        BALL_SOCKET,
        FIXED,
        GEAR,
        SPRING,
        POINT_TO_POINT,
        CONE_TWIST,
        DOF
    }
    
    /**
     * Collision filtering options.
     */
    interface CollisionFilter {
        int getGroup();
        int getMask();
        int getCategoryBits();
        int getMaskBits();
        static CollisionFilter defaultFilter() {
            return new CollisionFilter() {
                @Override public int getGroup() { return 0; }
                @Override public int getMask() { return -1; }
                @Override public int getCategoryBits() { return 1; }
                @Override public int getMaskBits() { return -1; }
            };
        }
    }
    
    /**
     * Rigid body configuration.
     */
    interface RigidBodyConfig {
        float getMass();
        float getLinearDamping();
        float getAngularDamping();
        boolean isKinematic();
        boolean isStatic();
        CollisionShape getCollisionShape();
        PhysicsMaterial getMaterial();
        Transform getInitialTransform();
        long getEntityId();
    }
    
    /**
     * A physics rigid body.
     */
    interface RigidBody {
        long getEntityId();
        float getMass();
        float getInverseMass();
        void setMass(float mass);
        float[] getLinearVelocity();
        void setLinearVelocity(float x, float y, float z);
        float[] getAngularVelocity();
        void setAngularVelocity(float x, float y, float z);
        float[] getLinearFactor();
        void setLinearFactor(float x, float y, float z);
        float[] getAngularFactor();
        void setAngularFactor(float x, float y, float z);
        void applyCentralForce(float x, float y, float z);
        void applyForce(float x, float y, float z, float pointX, float pointY, float pointZ);
        void applyCentralImpulse(float x, float y, float z);
        void applyImpulse(float x, float y, float z, float pointX, float pointY, float pointZ);
        void applyTorque(float x, float y, float z);
        void applyTorqueImpulse(float x, float y, float z);
        void clearForces();
        void setLinearDamping(float damping);
        float getLinearDamping();
        void setAngularDamping(float damping);
        float getAngularDamping();
        boolean isKinematic();
        void setKinematic(boolean kinematic);
        boolean isStatic();
        void setActivationState(ActivationState state);
        ActivationState getActivationState();
        void forceActivationState(ActivationState state);
        void activate();
        void deactivate();
        boolean isActive();
        void setCollisionShape(CollisionShape shape);
        CollisionShape getCollisionShape();
        void setMaterial(PhysicsMaterial material);
        PhysicsMaterial getMaterial();
        Transform getWorldTransform();
        void getWorldTransform(Transform transform);
        void setWorldTransform(Transform transform);
        void computeDeactivation(float linearThreshold, float angularThreshold);
        float getDeactivationTime();
        void setDeactivationTime(float time);
        void setFlags(int flags);
        int getFlags();
        void destroy();
    }
    
    /**
     * Activation states for rigid bodies.
     */
    enum ActivationState {
        ACTIVE_TAG,
        ISLAND_SLEEPING,
        WANTS_DEACTIVATION,
        DISABLE_DEACTIVATION,
        DISABLE_SIMULATION
    }
    
    /**
     * Collision shape configuration.
     */
    interface CollisionShapeConfig {
        ShapeType getType();
        float[] getDimensions();
        float getRadius();
        float getHeight();
        float[] getHalfExtents();
        float getMargin();
        void setMargin(float margin);
    }
    
    /**
     * Collision shape types.
     */
    enum ShapeType {
        BOX, SPHERE, CAPSULE, CYLINDER, CONE, MESH, CONVEX_HULL,
        COMPOUND, STATIC_MESH, HEIGHTFIELD, MULTISPHERE, BUFFER
    }
    
    /**
     * A collision shape.
     */
    interface CollisionShape {
        ShapeType getType();
        float getMargin();
        void setMargin(float margin);
        float[] getLocalScaling();
        void setLocalScaling(float x, float y, float z);
        AABB getAABB(Transform transform);
        float getBoundingSphereRadius();
        void calculateLocalInertia(float mass, float[] inertia);
        void destroy();
    }
    
    /**
     * Physics material with friction and restitution.
     */
    interface PhysicsMaterial {
        float getFriction();
        void setFriction(float friction);
        float getRestitution();
        void setRestitution(float restitution);
        float getRollingFriction();
        void setRollingFriction(float rollingFriction);
        float getContactStiffness();
        void setContactStiffness(float stiffness);
        float getContactDamping();
        void setContactDamping(float damping);
    }
    
    /**
     * Constraint configuration.
     */
    interface ConstraintConfig {
        float[] getPivotInA();
        float[] getPivotInB();
        float[] getAxisInA();
        float[] getAxisInB();
        float getLowerLimit();
        void setLowerLimit(float limit);
        float getUpperLimit();
        void setUpperLimit(float limit);
        boolean isLimitEnabled();
        void setLimitEnabled(boolean enabled);
        float getMaxMotorForce();
        void setMaxMotorForce(float force);
        boolean isMotorEnabled();
        void setMotorEnabled(boolean enabled);
        float getMotorTargetVelocity();
        void setMotorTargetVelocity(float velocity);
    }
    
    /**
     * A physics constraint.
     */
    interface PhysicsConstraint {
        ConstraintType getType();
        RigidBody getBodyA();
        RigidBody getBodyB();
        boolean isEnabled();
        void setEnabled(boolean enabled);
        int getOverrideNumSolverIterations();
        void setOverrideNumSolverIterations(int iterations);
        float getBreakingImpulseThreshold();
        void setBreakingImpulseThreshold(float threshold);
        boolean isBroken();
        float getAppliedImpulse();
        void destroy();
    }
    
    /**
     * Interface for custom physics actions.
     */
    interface PhysicsAction {
        void update(float deltaTime);
    }
    
    /**
     * Ray cast result.
     */
    interface RayCastResult {
        boolean hasHit();
        RigidBody getHitBody();
        CollisionShape getHitShape();
        float getHitFraction();
        float[] getHitPoint();
        float[] getHitNormal();
        long getHitEntityId();
    }
    
    /**
     * Sweep test result.
     */
    interface SweepResult {
        boolean hasHit();
        RigidBody getHitBody();
        CollisionShape getHitShape();
        float getHitFraction();
        Transform getHitTransform();
        float[] getHitPoint();
        float[] getHitNormal();
    }
    
    /**
     * Collision pair information.
     */
    interface CollisionPair {
        RigidBody getBodyA();
        RigidBody getBodyB();
        CollisionManifold getManifold();
    }
    
    /**
     * Collision manifold data.
     */
    interface CollisionManifold {
        int getNumContacts();
        float[] getContactPoint(int index);
        float getContactDistance(int index);
        float[] getContactNormal();
        float getAppliedImpulse();
    }
    
    /**
     * Transform representation.
     */
    interface Transform {
        float[] getTranslation();
        float[] getRotation();
        float[] getMatrix();
        void setTranslation(float x, float y, float z);
        void setRotation(float x, float y, float z, float w);
        void setRotation(float pitch, float yaw, float roll);
        void setMatrix(float[] matrix);
        void identity();
        void multiply(Transform other);
        void inverse();
        void transformPoint(float[] point);
        void transformVector(float[] vector);
    }
    
    /**
     * Debug drawing interface.
     */
    interface DebugDrawer {
        void drawLine(float[] from, float[] to, Color color);
        void drawBox(AABB box, Color color);
        void drawSphere(float[] center, float radius, Color color);
        void drawCylinder(float[] start, float[] end, float radius, Color color);
        void drawCapsule(float[] start, float[] end, float radius, Color color);
        void drawCone(float[] start, float[] end, float radius, Color color);
        void drawContactPoint(float[] point, float[] normal, float distance, int lifeTime);
        void drawTransform(Transform transform, float length);
        void drawText(float[] position, String text, Color color);
        void clearLines();
        void setDebugMode(int mode);
        int getDebugMode();
    }
    
    /**
     * Debug draw modes.
     */
    enum DebugDrawMode {
        NONE(0),
        DRAW_WIREFRAME(1),
        DRAW_AABB(2),
        DRAW_FEATURES_TEXT(4),
        DRAW_CONTACT_POINTS(8),
        NO_DEACTIVATION(16),
        SHOW_LINES(32),
        SHOW_CONTACT_GROUPS(64),
        CONSTRAINTS(128),
        CONSTRAINT_LIMITS(256),
        FAST_CONTACT_POINTS(512),
        MAX_DEBUG_DRAW_MODE(1023);
        
        final int value;
        DebugDrawMode(int value) { this.value = value; }
    }
    
    /**
     * Collision listener interface.
     */
    interface PhysicsCollisionListener {
        void collisionStarted(CollisionEvent event);
        void collisionEnded(CollisionEvent event);
        void collisionProcessed(CollisionEvent event);
    }
    
    /**
     * Collision event data.
     */
    interface CollisionEvent {
        RigidBody getBodyA();
        RigidBody getBodyB();
        CollisionManifold getManifold();
        float getAppliedImpulse();
        float getTimeOfImpact();
    }
    
    /**
     * Physics statistics.
     */
    interface PhysicsStatistics {
        int getActiveBodies();
        int getActiveConstraints();
        int getCollisionManifolds();
        int getSimulationSteps();
        float getSimulationTimeMs();
        float getBroadphaseTimeMs();
        float getNarrowphaseTimeMs();
        float getSolverTimeMs();
    }
}
