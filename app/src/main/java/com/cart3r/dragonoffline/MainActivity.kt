package com.cart3r.dragonoffline

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.MotionEvent
import android.view.View
import android.content.Context
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
        setContentView(GameView(this))
    }
}

private data class Mob(var x: Float, var hp: Int = 3, var alive: Boolean = true)
private class GameView(ctx: Context) : View(ctx) {
    private val prefs = ctx.getSharedPreferences("dragon_save", Context.MODE_PRIVATE)
    private val p = Paint().apply { isAntiAlias = false; typeface = Typeface.MONOSPACE }
    private val mobs = mutableListOf<Mob>()
    private var px = 0.18f
    private var facing = 1
    private var level = prefs.getInt("level", 1)
    private var exp = prefs.getInt("exp", 0)
    private var coins = prefs.getInt("coins", 0)
    private var hp = prefs.getInt("hp", 100)
    private var maxHp = 100 + (level - 1) * 15
    private var attackFlash = 0
    private var message = "Chao mung den Dao Gio!"
    private var messageTime = 180
    private var lastSpawn = 0
    private var moveDir = 0
    private var lastTime = System.currentTimeMillis()
    private var elapsed = 0f
    private val ground = 0.79f

    init { repeat(4) { mobs.add(Mob(0.48f + it * 0.13f)) } }

    private fun color(c: Int) { p.color = c }
    private fun rect(c: Canvas, x: Float, y: Float, w: Float, h: Float, col: Int) {
        p.color = col; c.drawRect(x, y, x+w, y+h, p)
    }
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, col: Int = Color.WHITE) {
        p.color = col; p.textSize = size; c.drawText(s, x, y, p)
    }
    private fun save() {
        prefs.edit().putInt("level", level).putInt("exp", exp)
            .putInt("coins", coins).putInt("hp", hp).apply()
    }
    private fun say(s: String) { message = s; messageTime = 150 }
    private fun attack() {
        attackFlash = 12
        val target = mobs.filter { it.alive && abs(it.x - px) < 0.19f }
            .minByOrNull { abs(it.x - px) }
        if (target != null) {
            target.hp--
            say("Trung muc tieu! -1 HP")
            if (target.hp <= 0) {
                target.alive = false
                exp += 5; coins += 2
                say("+5 EXP   +2 vang")
                if (exp >= level * 20) {
                    exp -= level * 20; level++; maxHp += 15; hp = maxHp
                    say("LEN CAP! Cap do $level")
                }
                save()
            }
        } else say("Khong co quai trong tam danh")
    }
    private fun spawn() {
        val x = if (px < .5f) .82f else .18f
        mobs.add(Mob(x))
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat(); val h = height.toFloat()
        if (w < 1 || h < 1) return
        px = (px + moveDir * 0.006f).coerceIn(0.06f, 0.94f)
        if (mobs.none { it.alive }) {
            lastSpawn++
            if (lastSpawn > 100) {
                mobs.clear()
                repeat(4) { mobs.add(Mob(0.42f + it * 0.14f)) }
                lastSpawn = 0
                say("Quai da xuat hien tro lai!")
            }
        } else lastSpawn = 0
        // Pixel-art sky and distant hills
        canvas.drawColor(Color.rgb(25, 42, 69))
        rect(canvas, 0f, h*.58f, w, h*.25f, Color.rgb(67, 112, 92))
        rect(canvas, 0f, h*.72f, w, h*.28f, Color.rgb(88, 67, 48))
        for (i in 0..8) {
            val xx = i*w/8
            rect(canvas, xx, h*.58f + (i%3)*h*.025f, w/8+2, h*.035f, Color.rgb(50, 91, 78))
        }
        // Sun and clouds
        rect(canvas, w*.78f, h*.12f, w*.075f, h*.11f, Color.rgb(255, 211, 100))
        rect(canvas, w*.12f, h*.18f, w*.12f, h*.025f, Color.rgb(173, 204, 215))
        rect(canvas, w*.16f, h*.15f, w*.07f, h*.03f, Color.rgb(173, 204, 215))

        // HUD
        rect(canvas, 12f, 12f, w*.34f, h*.17f, Color.rgb(13, 19, 34))
        text(canvas, "DAO GIO   LV.$level", 24f, h*.075f, h*.035f, Color.rgb(255, 220, 120))
        rect(canvas, 24f, h*.095f, w*.27f, h*.022f, Color.DKGRAY)
        rect(canvas, 24f, h*.095f, w*.27f*(hp.toFloat()/maxHp).coerceIn(0f,1f), h*.022f, Color.rgb(220, 65, 70))
        text(canvas, "HP $hp/$maxHp   VANG $coins", 24f, h*.155f, h*.026f)
        text(canvas, "EXP $exp/${level*20}", w*.72f, h*.07f, h*.03f, Color.WHITE)

        // Character: chunky original pixel adventurer
        val cx = px*w; val cy = h*ground
        rect(canvas, cx-w*.018f, cy-h*.105f, w*.036f, h*.055f, Color.rgb(255, 198, 145))
        rect(canvas, cx-w*.024f, cy-h*.12f, w*.048f, h*.025f, Color.rgb(45, 30, 25))
        rect(canvas, cx-w*.025f, cy-h*.05f, w*.05f, h*.075f, Color.rgb(42, 110, 210))
        rect(canvas, cx-w*.03f, cy+h*.02f, w*.022f, h*.045f, Color.rgb(35, 35, 48))
        rect(canvas, cx+w*.008f, cy+h*.02f, w*.022f, h*.045f, Color.rgb(35, 35, 48))
        rect(canvas, cx+(if(facing>0) w*.016f else -w*.034f), cy-h*.025f, w*.025f, h*.018f, Color.rgb(255, 220, 90))
        if (attackFlash > 0) {
            rect(canvas, cx + facing*w*.045f, cy-h*.04f, facing*w*.07f, h*.025f, Color.rgb(255, 245, 130))
            attackFlash--
        }

        // Mobs
        mobs.forEach { m ->
            if (m.alive) {
                val mx = m.x*w
                rect(canvas, mx-w*.022f, cy-h*.065f, w*.044f, h*.06f, Color.rgb(105, 190, 100))
                rect(canvas, mx-w*.027f, cy-h*.085f, w*.054f, h*.027f, Color.rgb(74, 143, 77))
                rect(canvas, mx-w*.014f, cy-h*.065f, w*.008f, h*.008f, Color.BLACK)
                rect(canvas, mx+w*.006f, cy-h*.065f, w*.008f, h*.008f, Color.BLACK)
                text(canvas, "HP ${m.hp}", mx-w*.025f, cy-h*.10f, h*.018f, Color.WHITE)
            }
        }
        // Message box
        if (messageTime > 0) {
            rect(canvas, w*.35f, h*.20f, w*.30f, h*.07f, Color.rgb(12, 17, 28))
            text(canvas, message, w*.37f, h*.245f, h*.026f, Color.rgb(255, 225, 130))
            messageTime--
        }

        // Controls
        drawButton(canvas, w*.04f, h*.82f, w*.12f, h*.13f, "<", Color.rgb(43, 70, 110))
        drawButton(canvas, w*.18f, h*.82f, w*.12f, h*.13f, ">", Color.rgb(43, 70, 110))
        drawButton(canvas, w*.72f, h*.82f, w*.12f, h*.13f, "DANH", Color.rgb(155, 54, 54))
        drawButton(canvas, w*.86f, h*.82f, w*.10f, h*.13f, "CHOI", Color.rgb(60, 105, 150))
        if (mobs.none { it.alive }) {
            text(canvas, "KHU VUC AN TOAN - QUAI SE XUAT HIEN LAI", w*.25f, h*.48f, h*.025f, Color.WHITE)
        }
        postInvalidateDelayed(33)
    }

    private fun drawButton(c: Canvas, x: Float, y: Float, w: Float, h: Float, label: String, col: Int) {
        rect(c, x, y, w, h, Color.BLACK)
        rect(c, x+3, y+3, w-6, h-6, col)
        p.textSize = h*.34f; p.color = Color.WHITE
        val tw = p.measureText(label)
        c.drawText(label, x+(w-tw)/2, y+h*.61f, p)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val w = width.toFloat(); val h = height.toFloat()
        val x = e.x; val y = e.y
        if (e.action == MotionEvent.ACTION_DOWN || e.action == MotionEvent.ACTION_MOVE) {
            if (y > h*.78f) {
                when {
                    x < w*.17f -> { moveDir = -1; facing = -1 }
                    x < w*.34f -> { moveDir = 1; facing = 1 }
                    x > w*.70f && x < w*.85f && e.action == MotionEvent.ACTION_DOWN -> { attack(); moveDir = 0 }
                    x > w*.85f && e.action == MotionEvent.ACTION_DOWN -> { say("Nhiem vu: Danh quai nhan EXP va vang"); moveDir = 0 }
                    else -> moveDir = 0
                }
            } else moveDir = 0
        } else if (e.action == MotionEvent.ACTION_UP || e.action == MotionEvent.ACTION_CANCEL) moveDir = 0
        return true
    }

    override fun onDetachedFromWindow() {
        save()
        super.onDetachedFromWindow()
    }
}
