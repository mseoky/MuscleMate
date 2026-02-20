// 파일: app/src/main/java/com/example/musclemate/pref/UserPrefs.kt
package com.example.musclemate.pref

import android.content.Context
import android.content.SharedPreferences

/**
 * SharedPreferences 기반으로
 * 1) 회원가입(register)
 * 2) 로그인(checkLogin)
 * 3) 현재 로그인된 사용자 정보 유지
 * 4) 프로필 정보(nickname, photoUri, age, gender) 저장/조회
 * 5) 로그아웃(logout)
 *
 * register(email, password): 신규 가입 성공 시 true, 이미 가입된 이메일이면 false
 * checkLogin(email, password): 로그인 성공 시 userId(>0)를 반환, 실패 시 0을 반환
 */
object UserPrefs {
    private const val PREF_NAME = "UserPrefs"
    private lateinit var prefs: SharedPreferences

    // -------------------------------
    // 내부에서 사용하는 키 상수들
    // -------------------------------

    // 1) 로그인 상태 저장용
    private const val KEY_LOGGED_IN_ID = "logged_in_user_id"
    private const val KEY_LOGGED_IN_EMAIL = "logged_in_email"

    // 2) 가입한 사용자 ID를 카운팅하기 위한 키
    private const val KEY_ID_COUNTER = "key_id_counter"

    // 3) 이메일 → ID 매핑: keyForEmailLookup(email) = "user_id_by_email_{email}"
    private fun keyForEmailLookup(email: String) = "user_id_by_email_$email"

    // 4) ID → 이메일 매핑: keyForUserEmail(id) = "user_email_{id}"
    private fun keyForUserEmail(id: Int) = "user_email_$id"

    // 5) ID → 비밀번호 매핑: keyForUserPassword(id) = "user_password_{id}"
    private fun keyForUserPassword(id: Int) = "user_password_$id"

    // 6) 프로필 관련 키 패턴 (기존 그대로 유지)
    private fun keyNickname(email: String) = "profile_nickname_$email"
    private fun keyPhotoUri(email: String) = "profile_photo_uri_$email"
    private fun keyAge(email: String) = "profile_age_$email"
    private fun keyGender(email: String) = "profile_gender_$email"

    // ---------------------------------
    // 초기화: 반드시 Application 또는 Activity 진입 시 한 번만 호출
    // ---------------------------------
    fun init(context: Context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    // ---------------------------------
    // 회원가입(register) / 로그인(checkLogin)
    // ---------------------------------

    /**
     * register(email, password):
     * - 이미 같은 이메일이 존재하면 false 반환
     * - 없으면 ID 카운터를 ++하고
     *   이메일→ID, ID→이메일, ID→비밀번호 순으로 저장한 뒤 true 반환
     */
    fun register(email: String, password: String): Boolean {
        // 1) 이미 등록된 이메일인지 확인
        val existingId = prefs.getInt(keyForEmailLookup(email), 0)
        if (existingId > 0) {
            // 이미 가입된 이메일이므로 false 반환
            return false
        }

        // 2) 새로운 ID 생성
        val newId = prefs.getInt(KEY_ID_COUNTER, 0) + 1

        // 3) SharedPreferences에 저장
        prefs.edit()
            .putInt(KEY_ID_COUNTER, newId)                      // ID 카운터 갱신
            .putInt(keyForEmailLookup(email), newId)             // 이메일 → ID
            .putString(keyForUserEmail(newId), email)            // ID → 이메일
            .putString(keyForUserPassword(newId), password)      // ID → 비밀번호
            .apply()

        return true
    }

    /**
     * checkLogin(email, password):
     * - 이메일→ID를 조회
     * - ID가 0 이하이면 로그인 실패(0 반환)
     * - ID가 존재하면 SharedPreferences에서 해당 ID로 저장된 비밀번호를 꺼내어 비교
     * - 일치하면 ID 반환, 불일치 시 0 반환
     */
    fun checkLogin(email: String, password: String): Int {
        val id = prefs.getInt(keyForEmailLookup(email), 0)
        if (id <= 0) {
            // 등록된 이메일이 아니라 로그인 실패
            return 0
        }

        // 저장된 비밀번호 가져오기
        val savedPw = prefs.getString(keyForUserPassword(id), null)
        return if (savedPw == password) id else 0
    }

    // ---------------------------------
    // 로그인 상태 유지용 프로퍼티
    // ---------------------------------

    var loggedInUserId: Int
        get() = prefs.getInt(KEY_LOGGED_IN_ID, -1)
        set(value) = prefs.edit().putInt(KEY_LOGGED_IN_ID, value).apply()

    var loggedInEmail: String?
        get() = prefs.getString(KEY_LOGGED_IN_EMAIL, null)
        set(value) = prefs.edit().putString(KEY_LOGGED_IN_EMAIL, value).apply()

    // ---------------------------------
    // 프로필 정보 저장/불러오기
    // ---------------------------------

    fun getNickname(email: String): String? =
        prefs.getString(keyNickname(email), "")

    fun setNickname(email: String, nickname: String) {
        prefs.edit().putString(keyNickname(email), nickname).apply()
    }

    fun getPhotoUri(email: String): String? =
        prefs.getString(keyPhotoUri(email), null)

    fun setPhotoUri(email: String, uri: String) {
        prefs.edit().putString(keyPhotoUri(email), uri).apply()
    }

    fun getAge(email: String): Int =
        prefs.getInt(keyAge(email), 0)

    fun setAge(email: String, age: Int) {
        prefs.edit().putInt(keyAge(email), age).apply()
    }

    fun getGender(email: String): String? =
        prefs.getString(keyGender(email), "")

    fun setGender(email: String, gender: String) {
        prefs.edit().putString(keyGender(email), gender).apply()
    }

    // ---------------------------------
    // 로그아웃 처리: 로그인 정보(아이디, 이메일) 삭제
    // ---------------------------------
    fun logout() {
        prefs.edit()
            .remove(KEY_LOGGED_IN_ID)
            .remove(KEY_LOGGED_IN_EMAIL)
            .apply()
    }
}
