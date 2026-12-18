package com.tenhenry.myapplication.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

const val MIN_BIRTH_YEAR = 1900

private fun utcFormat(pattern: String) =
    SimpleDateFormat(pattern, Locale.ROOT).apply { timeZone = TimeZone.getTimeZone("UTC") }

fun millisToIso(millis: Long): String = utcFormat("yyyy-MM-dd").format(Date(millis))

fun isoToMillis(iso: String): Long? =
    if (iso.isEmpty()) null else utcFormat("yyyy-MM-dd").parse(iso)?.time

fun isoToDisplay(iso: String): String =
    isoToMillis(iso)?.let { utcFormat("dd.MM.yyyy").format(Date(it)) }.orEmpty()

fun todayIso(): String = SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(Date())
