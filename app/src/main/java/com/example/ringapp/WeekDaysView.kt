package com.example.ringapp

import android.content.Context
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.marginEnd
import androidx.resourceinspection.annotation.Attribute

class WeekDaysView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val labels = listOf("L", "M", "M", "J", "V", "S", "D")
    private val dayViews = mutableListOf<TextView>()
    private val interactive: Boolean

    var onDaysChanged: ((Set<Int>) -> Unit)? = null

    var selectedDays: Set<Int>
        get() = dayViews.withIndex()
            .filter { it.value.isSelected }
            .map { it.index + 1 }
            .toSet()
        set(value) {
            dayViews.forEachIndexed { i, view -> view.isSelected = (i + 1) in value }
        }

    init {
        orientation = HORIZONTAL

        val a = context.obtainStyledAttributes(attrs, R.styleable.WeekDaysView)
        val size = a.getDimensionPixelSize(R.styleable.WeekDaysView_daySize, dp(26))
        val gap = a.getDimensionPixelSize(R.styleable.WeekDaysView_dayGap, dp(5))
        interactive = a.getBoolean(R.styleable.WeekDaysView_interactive, false)
        a.recycle()

        labels.forEachIndexed { index, label ->
            val day = TextView(context).apply {
                text = label
                gravity = Gravity.CENTER
                textSize = 11f
                typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
                setTextColor(ContextCompat.getColorStateList(context, R.color.DayInactiveText))
                setBackgroundResource(R.drawable.bg_week_days_circle)
                layoutParams = LayoutParams(size, size).apply {
                    if (index < labels.lastIndex) marginEnd = gap
                }
                if (interactive) {
                    setOnClickListener {
                        it.isSelected = !it.isSelected
                        onDaysChanged?.invoke(selectedDays)
                    }
                }
            }
            dayViews.add(day)
            addView(day)
        }

        if (isInEditMode) selectedDays = setOf(1, 2, 3, 4, 5)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}