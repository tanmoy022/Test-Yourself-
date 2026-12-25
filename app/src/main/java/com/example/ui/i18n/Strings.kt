package com.example.ui.i18n

import com.example.model.AppLanguage
import java.util.Locale

object Strings {
    fun optionMarker(index: Int, language: AppLanguage): String {
        val bn = listOf("ক", "খ", "গ", "ঘ")
        val en = listOf("A", "B", "C", "D")
        val list = if (language == AppLanguage.BN) bn else en
        return list.getOrElse(index) { (index + 1).toString() }
    }

    fun t(language: AppLanguage, bn: String, en: String): String =
        if (language == AppLanguage.BN) bn else en

    fun formatDuration(seconds: Long): String {
        val s = seconds.coerceAtLeast(0L)
        val m = s / 60
        val rem = s % 60
        return String.format(Locale.US, "%02d:%02d", m, rem)
    }

    fun formatNum(value: Double): String {
        return if (value == value.toLong().toDouble()) {
            value.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
        }
    }

    // Navigation labels
    fun tabHome(lang: AppLanguage) = t(lang, "হোম", "Home")
    fun tabScan(lang: AppLanguage) = t(lang, "স্ক্যান", "Scan")
    fun tabBank(lang: AppLanguage) = t(lang, "ব্যাংক", "Bank")
    fun tabExam(lang: AppLanguage) = t(lang, "পরীক্ষা", "Exam")
    fun tabStats(lang: AppLanguage) = t(lang, "পরিসংখ্যান", "Stats")

    // Common
    fun appTitle(lang: AppLanguage) = "Test yourself"
    fun appSubtitle(lang: AppLanguage) = t(lang, "ভর্তি প্রস্তুতি · অফলাইন", "Admission Prep · Offline")
    fun bookmarks(lang: AppLanguage) = t(lang, "বুকমার্ক", "Bookmarks")
    fun settingsTitle(lang: AppLanguage) = t(lang, "থিম ও সেটিংস", "Appearance & Settings")
    fun close(lang: AppLanguage) = t(lang, "বন্ধ করুন", "Close")
    fun save(lang: AppLanguage) = t(lang, "সংরক্ষণ", "Save")
    fun cancel(lang: AppLanguage) = t(lang, "বাতিল", "Cancel")
    fun delete(lang: AppLanguage) = t(lang, "মুছুন", "Delete")
    fun edit(lang: AppLanguage) = t(lang, "সম্পাদনা", "Edit")
    fun all(lang: AppLanguage) = t(lang, "সবগুলো", "All")
    fun search(lang: AppLanguage) = t(lang, "প্রশ্ন বা টপিক খুঁজুন...", "Search questions or topics...")
    fun loadSamplePack(lang: AppLanguage) = t(lang, "স্যাম্পল প্যাক লোড", "Load Sample Pack")
}
