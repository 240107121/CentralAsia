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
        item.price?.let { "¥${number.format(it)}" } ?: "价格面议"

    fun priceUnit(item: ServiceItem): String =
        if (item.price != null && item.priceUnit.isNotEmpty()) " / ${item.priceUnit}" else ""

    /** 20843754 → "2,084.4 万" */
    fun population(value: Long): String =
        String.format(Locale.CHINA, "%,.1f 万", value / 10_000.0)

    fun dateTime(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.CHINA).format(Date(millis))

    /** Material DatePicker returns UTC midnight millis. */
    fun utcDate(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.CHINA)
            .apply { timeZone = TimeZone.getTimeZone("UTC") }
            .format(Date(millis))
}
