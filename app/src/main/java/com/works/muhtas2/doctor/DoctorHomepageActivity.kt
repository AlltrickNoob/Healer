package com.works.muhtas2.doctor

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.works.muhtas2.AppLanguage
import com.google.firebase.auth.FirebaseAuth
import com.works.muhtas2.MainActivity
import com.works.muhtas2.NewsActivity
import com.works.muhtas2.R
import com.works.muhtas2.doctor.adapter.DoctorAppointmentAdapter
import com.works.muhtas2.doctor.services.DoctorAppointmentService

class DoctorHomepageActivity : AppCompatActivity() {
    lateinit var appointmentsList: ListView
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_doctor_homepage)

        appointmentsList = findViewById(R.id.appointmentsList)

        val doctorAppointmentService = DoctorAppointmentService()
        val doctorEmail =
            FirebaseAuth.getInstance().currentUser?.email // Doktor e-posta adresini buraya girin

        // Doktora ait randevuları çekiyoruz
        doctorAppointmentService.getAppointmentsForDoctor(doctorEmail!!) { appointments ->
            Log.d("appointments", appointments.toString())
            val adapter = DoctorAppointmentAdapter(this, appointments)
            appointmentsList.adapter = adapter

            appointmentsList.setOnItemLongClickListener { _, _, position, _ ->
                val selectedAppointment = appointments[position]

                AlertDialog.Builder(this)
                    .setTitle(R.string.cancel_appointment_title)
                    .setMessage(R.string.cancel_appointment_message)
                    .setPositiveButton(R.string.yes) { _, _ ->
                        // Randevuyu hem doktor koleksiyonundan hem de hasta koleksiyonundan sil
                        doctorAppointmentService.deleteAppointment(
                            doctorEmail,
                            selectedAppointment.patientEmail!!,
                            selectedAppointment.id!!
                        ) { success ->
                            if (success) {
                                Toast.makeText(
                                    this,
                                    getString(R.string.appointment_deleted),
                                    Toast.LENGTH_SHORT
                                ).show()
                                // Listenin güncellenmesi için randevuları tekrar çek
                                doctorAppointmentService.getAppointmentsForDoctor(doctorEmail) { updatedAppointments ->
                                    adapter.clear()
                                    adapter.addAll(updatedAppointments)
                                    adapter.notifyDataSetChanged()
                                }
                            } else {
                                Toast.makeText(
                                    this,
                                    getString(R.string.appointment_delete_failed),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    .setNegativeButton(R.string.no, null)
                    .show()

                true
            }
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.doctor_menu, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.doctor_profile -> {
                var intent = Intent(this, DoctorProfileActivity::class.java)
                startActivity(intent)
            }

            R.id.doctor_news -> {
                var intent = Intent(this, NewsActivity::class.java)
                startActivity(intent)
            }
            R.id.doctor_logout -> {
                AlertDialog.Builder(this).apply {
                    setTitle(R.string.logout_title)
                    setMessage(R.string.confirm_logout)
                    setPositiveButton(R.string.yes) { _, _ ->
                        FirebaseAuth.getInstance().signOut()
                        val intent = Intent(applicationContext, MainActivity::class.java)
                        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                        startActivity(intent)
                        finish()
                    }
                    setNegativeButton(R.string.no, null)

                }.create().show()
            }
            R.id.change_language -> AppLanguage.showLanguageDialog(this)
        }
        return super.onOptionsItemSelected(item)
    }
}

