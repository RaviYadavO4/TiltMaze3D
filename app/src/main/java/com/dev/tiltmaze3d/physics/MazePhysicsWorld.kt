package com.dev.tiltmaze3d.physics

import com.dev.tiltmaze3d.hardware.TiltVector
import com.dev.tiltmaze3d.model.MazeLevel
import com.dev.tiltmaze3d.model.Vec2Data
import org.jbox2d.callbacks.ContactImpulse
import org.jbox2d.callbacks.ContactListener
import org.jbox2d.collision.Manifold
import org.jbox2d.collision.shapes.CircleShape
import org.jbox2d.collision.shapes.PolygonShape
import org.jbox2d.common.Vec2
import org.jbox2d.dynamics.*
import org.jbox2d.dynamics.contacts.Contact
import kotlin.math.hypot

class MazePhysicsWorld(
    val worldWidthMeters: Float = 10f,
    val worldHeightMeters: Float = 18f,
    private val onWallHit: (intensity: Float) -> Unit = {}
) {
    private val world = World(Vec2(0f, 0f))
    private var ballBody: Body? = null

    val ballRadiusMeters = 0.42f
    var currentLevel: MazeLevel? = null
        private set

    init {
        // JBox2D Collision Listener for Haptic Feedback
        world.setContactListener(object : ContactListener {
            override fun beginContact(contact: Contact?) {}
            override fun endContact(contact: Contact?) {}
            override fun preSolve(contact: Contact?, oldManifold: Manifold?) {}

            override fun postSolve(contact: Contact?, impulse: ContactImpulse?) {
                impulse ?: return
                val normalImpulse = impulse.normalImpulses.firstOrNull() ?: 0f
                // Agar takkar ek minimum threshold se tez hai tabhi vibrate karein
                if (normalImpulse > 1.2f) {
                    val normalizedIntensity = (normalImpulse / 12f).coerceIn(0.15f, 1.0f)
                    onWallHit(normalizedIntensity)
                }
            }
        })
    }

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
            setAsBox(width / 2f, height / 2f)
        }
        val fixtureDef = FixtureDef().apply {
            shape = boxShape
            friction = 0.2f
            restitution = 0.35f
        }
        world.createBody(bodyDef).createFixture(fixtureDef)
    }

    private fun createBall(spawn: Vec2Data) {
        val bodyDef = BodyDef().apply {
            type = BodyType.DYNAMIC
            position.set(spawn.x, spawn.y)
            linearDamping = 0.6f
        }
        val circleShape = CircleShape().apply {
            m_radius = ballRadiusMeters
        }
        val fixtureDef = FixtureDef().apply {
            shape = circleShape
            density = 1.5f
            friction = 0.1f
            restitution = 0.45f
        }
        ballBody = world.createBody(bodyDef).apply {
            createFixture(fixtureDef)
        }
    }

    // Returns true agar ball kisi trap (Black Hole ya Active Laser) se takra gayi
    fun step(deltaTimeSeconds: Float, tilt: TiltVector, isLaserActive: Boolean): Boolean {
        val gravityMultiplier = 2.8f
        world.gravity = Vec2(tilt.x * gravityMultiplier, tilt.y * gravityMultiplier)

        val ball = ballBody ?: return false
        val level = currentLevel ?: return false

        // Black Hole gravity pull aur collision check
        for (trap in level.traps) {
            if (trap.type == "black_hole") {
                val dx = trap.x - ball.position.x
                val dy = trap.y - ball.position.y
                val dist = hypot(dx, dy)

                // Agar ball black hole ke paas aaye toh thoda khinchav (suction) lagega
                if (dist < trap.radius * 2.5f && dist > 0.05f) {
                    val pullForce = 6.0f / dist
                    ball.applyForceToCenter(Vec2((dx / dist) * pullForce, (dy / dist) * pullForce))
                }
                // Agar center mein gir gayi toh trap hit!
                if (dist < trap.radius * 0.85f) {
                    return true
                }
            } else if (trap.type == "laser" && isLaserActive) {
                // Line segment (x,y -> x2,y2) aur ball center ke beech shortest distance
                val distToLaser = pointToSegmentDistance(
                    ball.position.x, ball.position.y,
                    trap.x, trap.y, trap.x2, trap.y2
                )
                if (distToLaser < ballRadiusMeters * 0.9f) {
                    return true
                }
            }
        }

        world.step(deltaTimeSeconds, 8, 3)
        return false
    }

    private fun pointToSegmentDistance(px: Float, py: Float, x1: Float, y1: Float, x2: Float, y2: Float): Float {
        val l2 = (x2 - x1) * (x2 - x1) + (y2 - y1) * (y2 - y1)
        if (l2 == 0f) return hypot(px - x1, py - y1)
        val t = (((px - x1) * (x2 - x1) + (py - y1) * (y2 - y1)) / l2).coerceIn(0f, 1f)
        val projX = x1 + t * (x2 - x1)
        val projY = y1 + t * (y2 - y1)
        return hypot(px - projX, py - projY)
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
