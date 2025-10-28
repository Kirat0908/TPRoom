package br.unisanta.tpapproom.view

import android.R
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.room.Room
import br.unisanta.tpapproom.databinding.ActivityProfileBinding
import br.unisanta.tpapproom.db.AppDatabase
import br.unisanta.tpapproom.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {
    private lateinit var binding: ActivityProfileBinding
    private lateinit var db: AppDatabase
    private var userId: Int = -1
    private var currentUser: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.content)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        db = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "db-user"
        )
            .fallbackToDestructiveMigration()
            .build()

        userId = intent.getIntExtra("userId", -1)
        if (userId == -1) {
            Toast.makeText(this, "Usuário inválido", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadUser()

        binding.btnUpdate.setOnClickListener {
            val firstName = binding.edtName.text.toString()
            val age = binding.edtAge.text.toString().toIntOrNull() ?: 0
            val phone = binding.edtPhone.text.toString()
            val course = binding.edtCourse.text.toString()

            val user = currentUser
            if (user != null) {
                val updated = user.copy(firstName = firstName, age = age, phone = phone, course = course)
                lifecycleScope.launch {
                    withContext(Dispatchers.IO) {
                        db.userDao().updateUser(updated)
                    }
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@ProfileActivity,
                            "Dados atualizados",
                            Toast.LENGTH_SHORT
                        ).show()
                        currentUser = updated
                    }
                }
            }
        }
    }

    private fun loadUser() {
        lifecycleScope.launch {
            val user = withContext(Dispatchers.IO) {
                db.userDao().getById(userId)
            }
            if (user != null) {
                currentUser = user
                binding.edtUsername.setText(user.username)
                binding.edtName.setText(user.firstName)
                binding.edtAge.setText(user.age.toString())
                binding.edtPhone.setText(user.phone)
                binding.edtCourse.setText(user.course)
                binding.edtUsername.isEnabled = false
            } else {
                Toast.makeText(this@ProfileActivity, "Usuário não encontrado", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}