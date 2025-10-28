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
import br.unisanta.tpapproom.databinding.ActivityRegisterBinding
import br.unisanta.tpapproom.db.AppDatabase
import br.unisanta.tpapproom.model.User
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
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

        binding.btnSave.setOnClickListener {
            val username = binding.edtUsername.text.toString().trim()
            val password = binding.edtPassword.text.toString()
            val firstName = binding.edtName.text.toString()
            val ageStr = binding.edtAge.text.toString()
            val phone = binding.edtPhone.text.toString()
            val course = binding.edtCourse.text.toString()

            if (username.isEmpty() || password.isEmpty() || firstName.isEmpty()) {
                Toast.makeText(this, "Preencha nome, usuário e senha", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val age = ageStr.toIntOrNull() ?: 0

            lifecycleScope.launch {
                // checar se usuário existe
                val existing = withContext(Dispatchers.IO) { db.userDao().findByUsername(username) }
                if (existing != null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@RegisterActivity,
                            "Usuário já existe",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                val user = User(
                    username = username,
                    password = password,
                    firstName = firstName,
                    age = age,
                    phone = phone,
                    course = course
                )

                withContext(Dispatchers.IO) {
                    db.userDao().insertUser(user)
                }
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Usuário cadastrado com sucesso",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                }
            }
        }
    }
}