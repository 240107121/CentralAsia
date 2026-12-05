package com.centralasia.app.ui.common

import com.centralasia.app.data.model.ServiceItem
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Formatters {
    private val number = NumberFormat.getIntegerInstance(Locale.CHINA)

    fun price(item: ServiceItem): String =
        item.price?.let { "¥${number.format(it)}" } ?: "Price on request"

    fun priceUnit(item: ServiceItem): String =
        if (item.price != null && item.priceUnit.isNotEmpty()) " / ${item.priceUnit}" else ""

    /** 20843754 → "20.8 M" */
    fun population(value: Long): String =
        String.format(Locale.US, "%,.1f M", value / 1_000_000.0)

    fun dateTime(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(Date(millis))

    /** Material DatePicker returns UTC midnight millis. */
    fun utcDate(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(millis))
}
