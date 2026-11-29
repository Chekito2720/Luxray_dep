package com.luxray.widget

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.luxray.widget.databinding.ActivityLessonBinding

class LessonActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLessonBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLessonBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val leccionId = intent.getStringExtra(LuxRayWidgetProvider.EXTRA_LECCION_ID)
            ?: intent.data?.lastPathSegment.orEmpty()
        val cursoId = intent.getStringExtra(LuxRayWidgetProvider.EXTRA_CURSO_ID).orEmpty()
        val titulo = intent.getStringExtra(LuxRayWidgetProvider.EXTRA_TITULO)
            ?: "Actividad pendiente"
        val estado = intent.getStringExtra(LuxRayWidgetProvider.EXTRA_ESTADO).orEmpty()

        binding.lessonTitle.text = titulo
        binding.lessonCourse.text = "Curso: $cursoId"
        binding.lessonStatus.text = estado.ifBlank { "Pendiente" }

        val url = if (cursoId.isBlank()) {
            LuxRayApi.FRONTEND
        } else {
            "${LuxRayApi.FRONTEND}/cursos/$cursoId"
        }
        binding.buttonOpenLesson.setOnClickListener {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }
    }
}
