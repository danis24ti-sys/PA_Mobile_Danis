package com.example.projeklaundry_danis

import android.view.View
import android.widget.TextView

object CheckoutUi {
    fun setActiveStep(root: View, activeStep: Int) {
        val stepIds = listOf(
            R.id.stepService,
            R.id.stepAddress,
            R.id.stepSchedule,
            R.id.stepPayment
        )
        val primary = resolveColor(root, androidx.appcompat.R.attr.colorPrimary)
        val secondary = resolveColor(root, com.google.android.material.R.attr.colorOnSurfaceVariant)
        stepIds.forEachIndexed { index, id ->
            root.findViewById<TextView>(id)?.apply {
                setTextColor(if (index <= activeStep) primary else secondary)
                setTypeface(
                    typeface,
                    if (index == activeStep) android.graphics.Typeface.BOLD
                    else android.graphics.Typeface.NORMAL
                )
            }
        }
    }

    private fun resolveColor(view: View, attribute: Int): Int {
        val value = android.util.TypedValue()
        view.context.theme.resolveAttribute(attribute, value, true)
        return value.data
    }
}
