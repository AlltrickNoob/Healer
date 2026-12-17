package com.works.muhtas2

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.ImageView
import android.widget.Button
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.works.muhtas2.doctor.DoctorLoginActivity
import com.works.muhtas2.patient.PatientLoginActivity

class MainActivity : AppCompatActivity() {
    lateinit var patientButton : ImageView
    lateinit var doctorButton : ImageView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (AppCompatDelegate.getApplicationLocales().isEmpty) {
            AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
        }
        setContentView(R.layout.activity_main)

        patientButton = findViewById(R.id.patientButton)
        doctorButton = findViewById(R.id.doctorButton)
        findViewById<Button>(R.id.languageButton).setOnClickListener {
            AppLanguage.showLanguageDialog(this)
        }

        patientButton.setOnClickListener {
            val intent = Intent(this@MainActivity,PatientLoginActivity::class.java)
            startActivity(intent)

        }

        doctorButton.setOnClickListener {
            val intent = Intent(this@MainActivity,DoctorLoginActivity::class.java)
            startActivity(intent)

        }
    }
}