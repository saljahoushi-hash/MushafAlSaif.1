package com.alsaif.mushaf

import com.alsaif.mushaf.data.Arabic

/** لغة القوائم: نسخة bangla تعرض القوائم بالبنغالية، ونص المصحف يبقى كما هو */
val BANGLA_UI: Boolean = BuildConfig.BANGLA_UI

/** يختار النص حسب لغة القوائم */
fun tr(ar: String, bn: String): String = if (BANGLA_UI) bn else ar

private const val BN_DIGITS = "০১২৩৪৫৬৭৮৯"

/** الأرقام في القوائم: عربية أو بنغالية */
fun num(n: Int): String =
    if (BANGLA_UI) n.toString().map { c -> if (c.isDigit()) BN_DIGITS[c - '0'] else c }.joinToString("")
    else Arabic.digits(n)
