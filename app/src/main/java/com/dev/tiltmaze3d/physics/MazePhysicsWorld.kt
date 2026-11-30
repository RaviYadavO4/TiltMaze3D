package com.dev.tiltmaze3d.physics

import com.dev.tiltmaze3d.hardware.TiltVector
import com.dev.tiltmaze3d.model.MazeLevel
import com.dev.tiltmaze3d.model.Vec2Data
import org.jbox2d.collision.shapes.CircleShape
import org.jbox2d.collision.shapes.PolygonShape
import org.jbox2d.common.Vec2
import org.jbox2d.dynamics.*

class MazePhysicsWorld(
    val worldWidthMeters: Float = 10f,
    val worldHeightMeters: Float = 18f
) {
    private val world = World(Vec2(0f, 0f))
    private var ballBody: Body? = null

    val ballRadiusMeters = 0.42f
    var currentLevel: MazeLevel? = null
        private set

    fun loadLevel(level: MazeLevel) {
        currentLevel = level
        clearWorld()
        createOuterBoundaries()
        createWalls(level)
        createBall(level.spawn)
    }

    private fun clearWorld() {
        var body = world.bodyList
        while (body != null) {
            val next = body.next
            world.destroyBody(body)
            body = next
        }
    }

    // Screen ke chaaron taraf invisible boundary walls taaki ball bahar na gire
    private fun createOuterBoundaries() {
        val thickness = 0.5f
        createStaticBox(worldWidthMeters / 2f, -thickness / 2f, worldWidthMeters, thickness)
        createStaticBox(worldWidthMeters / 2f, worldHeightMeters + thickness / 2f, worldWidthMeters, thickness)
        createStaticBox(-thickness / 2f, worldHeightMeters / 2f, thickness, worldHeightMeters)
        createStaticBox(worldWidthMeters + thickness / 2f, worldHeightMeters / 2f, thickness, worldHeightMeters)
    }

    private fun createWalls(level: MazeLevel) {
        level.walls.forEach { wall ->
            createStaticBox(wall.x, wall.y, wall.width, wall.height)
        }
    }

    private fun createStaticBox(centerX: Float, centerY: Float, width: Float, height: Float) {
        val bodyDef = BodyDef().apply {
            type = BodyType.STATIC
            position.set(centerX, centerY)
        }
        val boxShape = PolygonShape().apply {
            setAsBox(width / 2f, height / 2f) // JBox2D half-width/height leta hai
        }
        val fixtureDef = FixtureDef().apply {
            shape = boxShape
            friction = 0.2f
            restitution = 0.35f // Wall bounce factor
        }
        world.createBody(bodyDef).createFixture(fixtureDef)
    }

    private fun createBall(spawn: Vec2Data) {
        val bodyDef = BodyDef().apply {
            type = BodyType.DYNAMIC
            position.set(spawn.x, spawn.y)
            linearDamping = 0.6f // Rolling friction ka ehsaas
        }
        val circleShape = CircleShape().apply {
            m_radius = ballRadiusMeters
        }
        val fixtureDef = FixtureDef().apply {
            shape = circleShape
            density = 1.5f
            friction = 0.1f
            restitution = 0.45f // Ball ki bounciness
        }
        ballBody = world.createBody(bodyDef).apply {
            createFixture(fixtureDef)
        }
    }

    fun step(deltaTimeSeconds: Float, tilt: TiltVector) {
        // Phone ke tilt ko amplify karke world gravity set karein
        val gravityMultiplier = 2.8f
        world.gravity = Vec2(tilt.x * gravityMultiplier, tilt.y * gravityMultiplier)

        // 60 FPS standard JBox2D physics step
        world.step(deltaTimeSeconds, 8, 3)
    }

    fun getBallPosition(): Vec2Data {
        val pos = ballBody?.position ?: Vec2(1f, 1f)
        return Vec2Data(pos.x, pos.y)
    }

    fun resetBall() {
        currentLevel?.let { level ->
            ballBody?.setTransform(Vec2(level.spawn.x, level.spawn.y), 0f)
            ballBody?.linearVelocity = Vec2(0f, 0f)
        }
    }
}
