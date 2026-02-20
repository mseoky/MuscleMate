// 파일: app/src/main/java/com/example/musclemate/pref/Prefs.kt
package com.example.musclemate.pref

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val PREFS_NAME = "MuscleMatePrefs"
    private const val KEY_DUMMY = "dummy_key" // 예시용

    private lateinit var preferences: SharedPreferences

    /** Application 또는 MainActivity 실행 시 한 번만 호출하세요. */
    fun init(context: Context) {
        preferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    // 예시 Getter/Setter (향후 로그인 기능, 설정 값 등 추가)
    var dummyValue: String?
        get() = preferences.getString(KEY_DUMMY, null)
        set(value) = preferences.edit().putString(KEY_DUMMY, value).apply()

    fun clearAll() {
        preferences.edit().clear().apply()
    }
}
