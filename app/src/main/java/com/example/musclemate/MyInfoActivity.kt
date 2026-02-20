// 파일: app/src/main/java/com/example/musclemate/MyInfoActivity.kt
package com.example.musclemate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.musclemate.databinding.ActivityMyInfoBinding
import com.example.musclemate.pref.UserPrefs

class MyInfoActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyInfoBinding
    private var isEditing = false

    // OpenDocument 런처: 이미지 선택 후 영구 퍼미션 요청
    private val openDocumentLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { selectedUri ->
            // 영구 퍼미션 확보
            contentResolver.takePersistableUriPermission(
                selectedUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
            // 이미지를 표시
            binding.ivProfilePhoto.setImageURI(selectedUri)
            // SharedPreferences에 저장
            UserPrefs.loggedInEmail?.let { email ->
                UserPrefs.setPhotoUri(email, selectedUri.toString())
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        UserPrefs.init(this)

        binding = ActivityMyInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        supportActionBar?.title = "내 정보"

        // 성별 Spinner 어댑터 연결
        ArrayAdapter.createFromResource(
            this,
            R.array.gender_options,
            android.R.layout.simple_spinner_item
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            binding.spinnerGender.adapter = this
        }

        // 로그인된 이메일 가져오기
        val email = UserPrefs.loggedInEmail
        if (email.isNullOrEmpty()) {
            Toast.makeText(this, "로그인된 사용자가 없습니다.", Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        binding.tvMyinfoEmail.text = email

        // 기존 프로필 정보 불러오기
        loadProfile(email)

        // 편집/저장 버튼 클릭
        binding.btnEditSave.setOnClickListener {
            toggleEditMode(email)
        }

        // 프로필 사진 클릭(편집 모드일 때만)
        binding.ivProfilePhoto.setOnClickListener {
            if (isEditing) {
                openDocumentLauncher.launch(arrayOf("image/*"))
            }
        }

        // 로그아웃 버튼 클릭
        binding.btnLogout.setOnClickListener {
            UserPrefs.logout()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    /**
     * SharedPreferences에서 불러온 URI를 setImageURI 하기 전에
     * SecurityException을 잡아서 앱이 튕기지 않도록 수정.
     */
    private fun loadProfile(email: String) {
        // 닉네임
        binding.etNickname.setText(UserPrefs.getNickname(email) ?: "")

        // 나이
        val age = UserPrefs.getAge(email)
        binding.etAge.setText(if (age > 0) age.toString() else "")

        // 성별
        UserPrefs.getGender(email)?.let { storedGender ->
            if (storedGender.isNotEmpty()) {
                val index = (binding.spinnerGender.adapter as ArrayAdapter<String>).getPosition(storedGender)
                if (index >= 0) binding.spinnerGender.setSelection(index)
            }
        }

        // 프로필 사진 URI 불러오기
        UserPrefs.getPhotoUri(email)?.let { uriString ->
            if (uriString.isNotEmpty()) {
                try {
                    val uri = Uri.parse(uriString)
                    binding.ivProfilePhoto.setImageURI(uri)
                } catch (ex: SecurityException) {
                    // 권한이 없으면 기본 아이콘( drawable/ic_baseline_account_circle_24 등)만 남겨두고
                    // 저장된 URI를 초기화(또는 지우기) 해서 다음에 다시 선택하도록 유도
                    UserPrefs.setPhotoUri(email, "")
                }
            }
        }

        // 처음에는 모두 읽기 전용 모드
        setFieldsEnabled(false)
        binding.btnEditSave.text = "편집"
        isEditing = false
    }

    /**
     * 편집 모드 ↔ 읽기 전용 모드 토글
     */
    private fun toggleEditMode(email: String) {
        isEditing = !isEditing
        if (isEditing) {
            binding.btnEditSave.text = "저장"
            setFieldsEnabled(true)
        } else {
            saveProfile(email)
            binding.btnEditSave.text = "편집"
            setFieldsEnabled(false)
            Toast.makeText(this, "프로필이 저장되었습니다.", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * SharedPreferences에 닉네임, 나이, 성별 저장
     */
    private fun saveProfile(email: String) {
        val nickname = binding.etNickname.text.toString().trim()
        val ageText = binding.etAge.text.toString().trim()
        val gender = binding.spinnerGender.selectedItem as String

        if (nickname.isNotEmpty()) {
            UserPrefs.setNickname(email, nickname)
        }
        val age = ageText.toIntOrNull() ?: 0
        if (age > 0) {
            UserPrefs.setAge(email, age)
        }
        UserPrefs.setGender(email, gender)
        // 사진 URI는 OpenDocument 콜백에서 이미 저장됨
    }

    /**
     * EditText와 Spinner 활성/비활성 조절
     */
    private fun setFieldsEnabled(enabled: Boolean) {
        binding.etNickname.isEnabled = enabled
        binding.etAge.isEnabled = enabled
        binding.spinnerGender.isEnabled = enabled
        // 프로필 사진은 클릭 리스너 단에서 isEditing 체크
    }
}
