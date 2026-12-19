package com.carrom.aihelper

import android.app.Activity
import android.os.Bundle
import android.graphics.*
import android.view.*
import android.widget.*
import kotlin.math.*

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(20, 22, 28))
        }
        val title = TextView(this).apply {
            text = "Carrom AI Helper"
            textSize = 24f
            setTextColor(Color.WHITE)
            setPadding(4, 8, 4, 8)
        }
        val info = TextView(this).apply {
            text = "Board practice prototype • Drag the striker to preview 5 aim paths"
            textSize = 14f
            setTextColor(Color.LTGRAY)
            setPadding(4, 4, 4, 12)
        }
        val board = BoardView(this)
        val reset = Button(this).apply {
            text = "Reset board"
            setOnClickListener { board.resetBoard() }
        }
        layout.addView(title)
        layout.addView(info)
        layout.addView(board, LinearLayout.LayoutParams(-1, 0, 1f))
        layout.addView(reset)
        setContentView(layout)
    }
}

private data class Coin(var x: Float, var y: Float, val color: Int, val r: Float = 13f)

class BoardView(context: android.content.Context) : View(context) {
    private val wood = Paint(3)
    private val line = Paint(3).apply { style = Paint.Style.STROKE; strokeWidth = 3f }
    private val fill = Paint(3).apply { style = Paint.Style.FILL }
    private var strikerX = 0f
    private var strikerY = 0f
    private var dragging = false
    private val coins = mutableListOf<Coin>()
    private var board = RectF()
    init { resetBoard() }
    fun resetBoard() {
        coins.clear()
        coins.add(Coin(.50f, .43f, Color.BLACK))
        coins.add(Coin(.43f, .50f, Color.WHITE))
        coins.add(Coin(.57f, .50f, Color.WHITE))
        coins.add(Coin(.50f, .57f, Color.RED))
        coins.add(Coin(.38f, .39f, Color.BLACK))
        coins.add(Coin(.62f, .61f, Color.BLACK))
        strikerX = .5f
        strikerY = .84f
        invalidate()
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val side = min(width.toFloat(), height.toFloat() * .92f)
        val left = (width - side) / 2f
        val top = (height - side) / 2f
        board.set(left, top, left + side, top + side)
        fill.color = Color.rgb(183, 123, 68); canvas.drawRoundRect(board, 18f, 18f, fill)
        val inset = side * .09f
        val inner = RectF(left+inset, top+inset, left+side-inset, top+side-inset)
        fill.color = Color.rgb(238, 207, 157); canvas.drawRect(inner, fill)
        line.color = Color.rgb(90, 48, 24); canvas.drawRect(inner, line)
        val cx = board.centerX(); val cy = board.centerY()
        line.color = Color.rgb(150, 75, 35); line.strokeWidth = 2f
        canvas.drawCircle(cx, cy, side*.19f, line)
        canvas.drawCircle(cx, cy, side*.07f, line)
        // pockets
        fill.color = Color.BLACK
        val pr = side*.045f
        listOf(left+inset, left+side-inset).forEach { x ->
            listOf(top+inset, top+side-inset).forEach { y -> canvas.drawCircle(x,y,pr,fill) }
        }
        // five candidate aim paths, direct thin lines on board
        val sx = left + strikerX*side
        val sy = top + strikerY*side
        val target = coins.minByOrNull { hypot((left+it.x*side)-sx, (top+it.y*side)-sy) }
        if (target != null) {
            val tx = left + target.x*side; val ty = top + target.y*side
            for (i in -2..2) {
                val offset = i * side * .055f
                line.color = when(i) { 0 -> Color.rgb(0, 110, 255); else -> Color.argb(155, 20, 90, 220) }
                line.strokeWidth = if(i==0) 4f else 2f
                canvas.drawLine(sx, sy, tx+offset, ty-offset*.25f, line)
            }
        }
        coins.forEach { c ->
            fill.color = c.color
            canvas.drawCircle(left+c.x*side, top+c.y*side, c.r*side/350f, fill)
            line.color = Color.DKGRAY; line.strokeWidth = 1.5f
            canvas.drawCircle(left+c.x*side, top+c.y*side, c.r*side/350f, line)
        }
        fill.color = Color.rgb(35, 105, 220)
        canvas.drawCircle(sx, sy, side*.035f, fill)
        line.color = Color.WHITE; line.strokeWidth = 2f
        canvas.drawCircle(sx, sy, side*.035f, line)
        fill.color = Color.WHITE
        fill.textSize = 12f
        canvas.drawText("Drag blue striker to aim", left+12f, top+side+18f, fill)
    }
    override fun onTouchEvent(event: MotionEvent): Boolean {
        val side = board.width()
        if (side <= 0f) return true
        when(event.action) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_MOVE -> {
                val nx = ((event.x-board.left)/side).coerceIn(.12f,.88f)
                val ny = ((event.y-board.top)/side).coerceIn(.70f,.90f)
                if (event.action == MotionEvent.ACTION_DOWN) dragging = true
                if (dragging) { strikerX=nx; strikerY=ny; invalidate() }
                return true
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> { dragging=false; return true }
        }
        return true
    }
}
