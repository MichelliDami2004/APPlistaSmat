package com.example.listasmart.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.listasmart.R

class SparklineView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0,
) : View(context, attrs, defStyle) {

    private var values: List<Long> = emptyList()

    private val lineColor = ContextCompat.getColor(context, R.color.brand_orange)

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        color = lineColor
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = (lineColor and 0x00FFFFFF) or 0x22000000
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = lineColor
    }

    fun setValues(values: List<Long>) {
        this.values = values
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (values.size < 2) return

        val pad = dp(6f)
        val usableW = width - pad * 2
        val usableH = height - pad * 2
        val min = values.min()
        val max = values.max()
        val range = (max - min).coerceAtLeast(1L).toFloat()
        val stepX = usableW / (values.size - 1)
        val baseline = height - pad

        fun px(i: Int) = pad + stepX * i
        fun py(v: Long) = pad + usableH - ((v - min) / range) * usableH

        val line = Path()
        val fill = Path()
        values.forEachIndexed { i, v ->
            val x = px(i)
            val y = py(v)
            if (i == 0) {
                line.moveTo(x, y)
                fill.moveTo(x, baseline)
                fill.lineTo(x, y)
            } else {
                line.lineTo(x, y)
                fill.lineTo(x, y)
            }
        }
        fill.lineTo(px(values.size - 1), baseline)
        fill.close()

        canvas.drawPath(fill, fillPaint)
        canvas.drawPath(line, linePaint)
        canvas.drawCircle(px(values.size - 1), py(values.last()), dp(4f), dotPaint)
    }

    private fun dp(value: Float): Float = value * resources.displayMetrics.density
}
