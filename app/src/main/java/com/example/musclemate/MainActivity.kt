// 파일: app/src/main/java/com/example/musclemate/MainActivity.kt
package com.example.musclemate

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.musclemate.pref.UserPrefs

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // SharedPreferences 초기화
        UserPrefs.init(this)

        // 1) 로그인 상태 체크: userId가 -1이면 미로그인, 아니면 이미 로그인
        if (UserPrefs.loggedInUserId != -1) {
            // 이미 로그인 상태 → HomeActivity로 이동
            startActivity(Intent(this, HomeActivity::class.java))
        } else {
            // 로그인이 안 돼 있으면 LoginActivity로 이동
            startActivity(Intent(this, LoginActivity::class.java))
        }
        finish() // MainActivity는 화면에 띄우지 않고 바로 꺼버림
    }
}
