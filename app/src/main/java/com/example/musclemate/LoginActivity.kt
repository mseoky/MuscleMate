// 파일: app/src/main/java/com/example/musclemate/LoginActivity.kt
package com.example.musclemate

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.musclemate.databinding.ActivityLoginBinding
import com.example.musclemate.pref.UserPrefs

class LoginActivity : AppCompatActivity() {

    // ① ViewBinding 객체 선언
    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserPrefs.init(this)

        // ② 바인딩 인플레이트 및 레이아웃 설정
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "로그인"

        // ③ 뷰에 대한 별도 findViewById 호출 없이, binding 객체로 직접 접근
        binding.login.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            // 이메일/비밀번호 비어 있는지 확인
            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "이메일과 비밀번호를 입력하세요.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // UserPrefs.checkLogin 로직 예시
            val userId = UserPrefs.checkLogin(email, password)
            if (userId > 0) {
                // 로그인 성공 → HomeActivity 로 이동
                UserPrefs.loggedInUserId = userId
                UserPrefs.loggedInEmail = email
                startActivity(Intent(this, HomeActivity::class.java))
                finish()
            } else {
                Toast.makeText(this, "로그인 정보가 올바르지 않습니다.", Toast.LENGTH_SHORT).show()
            }
        }

        // “회원가입으로 이동” 텍스트 클릭 시 RegisterActivity 호출
        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }
}
