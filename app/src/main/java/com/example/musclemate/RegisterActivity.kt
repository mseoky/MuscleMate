// 파일: app/src/main/java/com/example/musclemate/RegisterActivity.kt
package com.example.musclemate

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.musclemate.databinding.ActivityRegisterBinding
import com.example.musclemate.pref.UserPrefs

class RegisterActivity : AppCompatActivity() {

    // ① ViewBinding 객체 선언
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserPrefs.init(this)

        // ② binding inflate 및 setContentView
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = "회원가입"

        // ③ 레이아웃 뷰 클릭 리스너 설정
        binding.btnRegister.setOnClickListener {
            // binding.etRegisterEmail, binding.etRegisterPassword 등 View에 바로 접근
            val email = binding.etRegisterEmail.text.toString().trim()
            val pw = binding.etRegisterPassword.text.toString().trim()
            val pwConfirm = binding.etRegisterPasswordConfirm.text.toString().trim()

            when {
                email.isEmpty() || pw.isEmpty() || pwConfirm.isEmpty() -> {
                    Toast.makeText(this, "모든 항목을 입력하세요.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                pw != pwConfirm -> {
                    Toast.makeText(this, "비밀번호가 일치하지 않습니다.", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                else -> {
                    val registered = UserPrefs.register(email, pw)
                    if (registered) {
                        Toast.makeText(this, "회원가입 성공! 로그인 화면으로 이동합니다.", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, LoginActivity::class.java))
                        finish()
                    } else {
                        Toast.makeText(this, "이미 가입된 이메일입니다.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
